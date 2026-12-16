package com.perfume.perfume_api.storage.repository;

import com.perfume.perfume_api.storage.entity.StorageDeletionJob;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StorageDeletionJobRepository
        extends JpaRepository<StorageDeletionJob, UUID> {

    // 동일한 파일에 대한 삭제 작업 등록 여부 확인
    boolean existsByObjectPath(String objectPath);

    // 실행 시간이 도래한 삭제 작업 ID 조회
    @Query("""
            SELECT j.id
            FROM StorageDeletionJob j
            WHERE j.nextRetryAt <= :now
            ORDER BY j.nextRetryAt ASC
            """)
    List<UUID> findReadyJobIds(
            @Param("now") Instant now,
            Pageable pageable
    );

    // 삭제 작업 조회 및 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT j
            FROM StorageDeletionJob j
            WHERE j.id = :id
            """)
    Optional<StorageDeletionJob> findByIdForUpdate(
            @Param("id") UUID id
    );

    // 특정 회원의 전체 미처리 삭제 작업 조회 및 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT j
            FROM StorageDeletionJob j
            WHERE j.objectPath LIKE :pathPattern
            ORDER BY j.id ASC
            """)
    List<StorageDeletionJob> findAllByUserPathForUpdate(
            @Param("pathPattern") String pathPattern
    );

    // 일정 시간이 지난 고아 파일 후보 조회
    @Query(
            value = """
                    SELECT o.name
                    FROM storage.objects o
                    WHERE o.bucket_id = :bucket
                      AND o.created_at <= :cutoff
                      AND o.name ~ :pathPattern
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.memory_photos mp
                          WHERE mp.object_path = o.name
                      )
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.storage_deletion_jobs j
                          WHERE j.object_path = o.name
                      )
                    ORDER BY o.created_at ASC, o.name ASC
                    LIMIT 100
                    """,
            nativeQuery = true
    )
    List<String> findOrphanObjectPaths(
            @Param("bucket") String bucket,
            @Param("cutoff") Instant cutoff,
            @Param("pathPattern") String pathPattern
    );

    // 고아 파일 재확인 및 삭제 작업 등록
    @Modifying
    @Query(
            value = """
                    INSERT INTO public.storage_deletion_jobs (
                        object_path
                    )
                    SELECT o.name
                    FROM storage.objects o
                    WHERE o.bucket_id = :bucket
                      AND o.name = :objectPath
                      AND o.created_at <= :cutoff
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.memory_photos mp
                          WHERE mp.object_path = o.name
                      )
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.storage_deletion_jobs j
                          WHERE j.object_path = o.name
                      )
                    ON CONFLICT (object_path) DO NOTHING
                    """,
            nativeQuery = true
    )
    int enqueueOrphanIfEligible(
            @Param("bucket") String bucket,
            @Param("objectPath") String objectPath,
            @Param("cutoff") Instant cutoff
    );

    // 회원 탈퇴 시 특정 회원의 고아 파일 전체 조회
    @Query(
            value = """
                    SELECT o.name
                    FROM storage.objects o
                    WHERE o.bucket_id = :bucket
                      AND o.name LIKE :userPath
                      AND o.name ~ :pathPattern
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.memory_photos mp
                          WHERE mp.object_path = o.name
                      )
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.storage_deletion_jobs j
                          WHERE j.object_path = o.name
                      )
                    ORDER BY o.name ASC
                    """,
            nativeQuery = true
    )
    List<String> findOrphanObjectPathsByUser(
            @Param("bucket") String bucket,
            @Param("userPath") String userPath,
            @Param("pathPattern") String pathPattern
    );
}
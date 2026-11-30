package com.perfume.perfume_api.user.deletion.repository;

import com.perfume.perfume_api.user.deletion.entity.AccountDeletionJob;
import com.perfume.perfume_api.user.deletion.enums.AccountDeletionStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountDeletionJobRepository
        extends JpaRepository<AccountDeletionJob, UUID> {

    // 기존 회원 탈퇴 작업 조회
    Optional<AccountDeletionJob> findByFirebaseUid(
            String firebaseUid
    );

    // 회원 탈퇴 요청 여부 확인
    boolean existsByFirebaseUid(
            String firebaseUid
    );

    // 재시도 시간이 도래한 작업 조회
    List<AccountDeletionJob>
    findTop100ByStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
            AccountDeletionStatus status,
            Instant now
    );

    // 회원 탈퇴 작업 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT j
            FROM AccountDeletionJob j
            WHERE j.id = :id
            """)
    Optional<AccountDeletionJob> findByIdForUpdate(
            @Param("id") UUID id
    );
}
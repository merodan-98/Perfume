package com.perfume.perfume_api.memory.repository;

import com.perfume.perfume_api.memory.entity.MemoryPhoto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemoryPhotoRepository
        extends JpaRepository<MemoryPhoto, UUID> {

    // 특정 추억의 사진 목록 조회
    List<MemoryPhoto> findAllByMemoryIdOrderBySortOrderAsc(
            UUID memoryId
    );

    // 사진 ID, 추억 ID, 사용자 소유권 확인
    Optional<MemoryPhoto> findByIdAndMemoryIdAndMemoryUserFirebaseUid(
            UUID id,
            UUID memoryId,
            String firebaseUid
    );

    // 특정 회원의 전체 사진 저장 경로 조회
    @Query("""
            SELECT mp.objectPath
            FROM MemoryPhoto mp
            WHERE mp.memory.user.id = :userId
            """)
    List<String> findObjectPathsByUserId(
            @Param("userId") UUID userId
    );
}
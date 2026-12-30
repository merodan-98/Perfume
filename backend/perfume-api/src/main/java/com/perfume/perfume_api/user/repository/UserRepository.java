package com.perfume.perfume_api.user.repository;

import com.perfume.perfume_api.user.entity.User;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository
        extends JpaRepository<User, UUID> {

    // Firebase UID 기준 사용자 조회
    Optional<User> findByFirebaseUid(String firebaseUid);

    // 이메일 중복 여부 확인
    boolean existsByEmail(String email);

    // Firebase UID 기준 사용자 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT u
            FROM User u
            WHERE u.firebaseUid = :firebaseUid
            """)
    Optional<User> findByFirebaseUidForUpdate(
            @Param("firebaseUid") String firebaseUid
    );

    // 회원 UUID 기준 사용자 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT u
            FROM User u
            WHERE u.id = :id
            """)
    Optional<User> findByIdForUpdate(
            @Param("id") UUID id
    );
}
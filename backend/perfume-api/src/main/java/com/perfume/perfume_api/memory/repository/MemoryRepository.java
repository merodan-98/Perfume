package com.perfume.perfume_api.memory.repository;

import com.perfume.perfume_api.memory.entity.Memory;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemoryRepository
        extends JpaRepository<Memory, UUID>,
                JpaSpecificationExecutor<Memory> {

    // 추억 상세 조회 및 소유권 확인
    Optional<Memory> findByIdAndUserFirebaseUid(
            UUID id,
            String firebaseUid
    );

    // 추억 조회 및 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT m FROM Memory m
            WHERE m.id = :id
            AND m.user.firebaseUid = :firebaseUid
            """)
    Optional<Memory> findByIdAndUserFirebaseUidForUpdate(
            @Param("id") UUID id,
            @Param("firebaseUid") String firebaseUid
    );

    // 캘린더 날짜별 추억 개수 조회
    @Query(value = """
            SELECT
                TO_CHAR(
                    m.visited_at AT TIME ZONE 'Asia/Seoul',
                    'YYYY-MM-DD'
                ) AS "date",
                COUNT(*) AS "memoryCount"
            FROM memories m
            WHERE m.user_id = :userId
            AND m.visited_at >= :startDate
            AND m.visited_at < :endDate
            GROUP BY 1
            ORDER BY 1 ASC
            """, nativeQuery = true)
    List<CalendarDay> findCalendarDays(
            @Param("userId") UUID userId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate
    );

    // 캘린더 조회 결과
    interface CalendarDay {

        String getDate();

        Long getMemoryCount();
    }
}
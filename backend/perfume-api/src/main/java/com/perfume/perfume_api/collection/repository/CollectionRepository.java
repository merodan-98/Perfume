package com.perfume.perfume_api.collection.repository;

import com.perfume.perfume_api.collection.entity.MemoryCollection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CollectionRepository
        extends JpaRepository<MemoryCollection, UUID> {

    // 사용자별 컬렉션 목록 조회
    List<MemoryCollection> findAllByUserIdOrderByCreatedAtDescIdDesc(
            UUID userId
    );

    // 컬렉션 상세 조회 및 소유권 확인
    Optional<MemoryCollection> findByIdAndUserId(
            UUID id,
            UUID userId
    );

    // 컬렉션별 추억 개수 및 기록 기간 조회
    @Query("""
            SELECT
                c.id AS collectionId,
                COUNT(m.id) AS memoryCount,
                MIN(m.visitedAt) AS firstVisitedAt,
                MAX(m.visitedAt) AS lastVisitedAt
            FROM MemoryCollection c
            LEFT JOIN c.memories m
                ON m.user.id = c.user.id
            WHERE c.user.id = :userId
            AND c.id IN :collectionIds
            GROUP BY c.id
            """)
    List<CollectionSummary> findSummaries(
            @Param("userId") UUID userId,
            @Param("collectionIds") List<UUID> collectionIds
    );

    // 컬렉션별 대표 이미지 조회
    @Query(value = """
            SELECT DISTINCT ON (cm.collection_id)
                cm.collection_id AS "collectionId",
                mp.object_path AS "objectPath",
                s.album_image AS "albumImage"
            FROM collection_memories cm
            JOIN collections c
                ON c.id = cm.collection_id
            JOIN memories m
                ON m.id = cm.memory_id
            JOIN songs s
                ON s.id = m.song_id
            LEFT JOIN memory_photos mp
                ON mp.memory_id = m.id
            WHERE c.user_id = :userId
            AND m.user_id = :userId
            AND c.id IN (:collectionIds)
            AND (
                mp.id IS NOT NULL
                OR NULLIF(TRIM(s.album_image), '') IS NOT NULL
            )
            ORDER BY
                cm.collection_id,
                (mp.id IS NULL),
                m.visited_at DESC,
                m.id DESC,
                mp.sort_order ASC,
                mp.id ASC
            """, nativeQuery = true)
    List<CollectionCover> findCovers(
            @Param("userId") UUID userId,
            @Param("collectionIds") List<UUID> collectionIds
    );

    // 컬렉션 요약 조회 결과
    interface CollectionSummary {

        UUID getCollectionId();

        Long getMemoryCount();

        OffsetDateTime getFirstVisitedAt();

        OffsetDateTime getLastVisitedAt();
    }

    // 컬렉션 대표 이미지 조회 결과
    interface CollectionCover {

        UUID getCollectionId();

        String getObjectPath();

        String getAlbumImage();
    }
}
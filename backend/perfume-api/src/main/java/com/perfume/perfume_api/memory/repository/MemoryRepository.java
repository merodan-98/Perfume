package com.perfume.perfume_api.memory.repository;

import com.perfume.perfume_api.memory.dto.PlaceSoundtrackResponse;
import com.perfume.perfume_api.memory.entity.Memory;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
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
    // 월간 결산에서도 재사용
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

    // 지도 화면 영역 내 추억 조회
    @Query(value = """
            SELECT
                m.id AS id,
                m.place_name AS "placeName",
                m.latitude AS latitude,
                m.longitude AS longitude,
                s.title AS title,
                s.artist AS artist,
                s.album_image AS "albumImage",
                CAST(NULL AS DOUBLE PRECISION) AS "distanceMeters"
            FROM memories m
            JOIN songs s
                ON s.id = m.song_id
            WHERE m.user_id = :userId
            AND m.latitude BETWEEN :south AND :north
            AND (
                (
                    :west <= :east
                    AND m.longitude BETWEEN :west AND :east
                )
                OR
                (
                    :west > :east
                    AND (
                        m.longitude >= :west
                        OR m.longitude <= :east
                    )
                )
            )
            ORDER BY
                m.visited_at DESC,
                m.id DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<MemoryMapResult> findMapMemories(
            @Param("userId") UUID userId,
            @Param("south") double south,
            @Param("north") double north,
            @Param("west") double west,
            @Param("east") double east,
            @Param("limit") int limit
    );

    // 특정 위치를 중심으로 반경 내 추억 조회
    @Query(value = """
            SELECT
                nearby.id,
                nearby."placeName",
                nearby.latitude,
                nearby.longitude,
                nearby.title,
                nearby.artist,
                nearby."albumImage",
                nearby."distanceMeters"
            FROM (
                SELECT
                    m.id AS id,
                    m.place_name AS "placeName",
                    m.latitude AS latitude,
                    m.longitude AS longitude,
                    s.title AS title,
                    s.artist AS artist,
                    s.album_image AS "albumImage",
                    (
                        2.0 * 6371000.0 * ASIN(
                            SQRT(
                                LEAST(
                                    1.0,
                                    GREATEST(
                                        0.0,
                                        POWER(
                                            SIN(
                                                RADIANS(
                                                    m.latitude - :latitude
                                                ) / 2.0
                                            ),
                                            2
                                        )
                                        +
                                        COS(RADIANS(:latitude))
                                        *
                                        COS(RADIANS(m.latitude))
                                        *
                                        POWER(
                                            SIN(
                                                RADIANS(
                                                    m.longitude - :longitude
                                                ) / 2.0
                                            ),
                                            2
                                        )
                                    )
                                )
                            )
                        )
                    ) AS "distanceMeters"
                FROM memories m
                JOIN songs s
                    ON s.id = m.song_id
                WHERE m.user_id = :userId
                AND m.latitude BETWEEN -90.0 AND 90.0
                AND m.longitude BETWEEN -180.0 AND 180.0
            ) nearby
            WHERE nearby."distanceMeters" <= :radiusMeters
            ORDER BY
                nearby."distanceMeters" ASC,
                nearby.id ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<MemoryMapResult> findNearbyMemories(
            @Param("userId") UUID userId,
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("limit") int limit
    );

    // 장소별 사운드트랙 조회
    @Query("""
            SELECT new com.perfume.perfume_api.memory.dto.PlaceSoundtrackResponse(
                s.provider,
                s.providerSongId,
                s.title,
                s.artist,
                s.albumImage,
                COUNT(m.id)
            )
            FROM Memory m
            JOIN m.song s
            WHERE m.user.id = :userId
            AND TRIM(m.placeName) = :placeName
            AND (
                :address = ''
                OR TRIM(m.address) = :address
            )
            GROUP BY
                s.id,
                s.provider,
                s.providerSongId,
                s.title,
                s.artist,
                s.albumImage
            ORDER BY
                COUNT(m.id) DESC,
                s.id ASC
            """)
    List<PlaceSoundtrackResponse> findPlaceSoundtrack(
            @Param("userId") UUID userId,
            @Param("placeName") String placeName,
            @Param("address") String address,
            Pageable pageable
    );

    // Life Soundtrack 기본 통계
    @Query(value = """
            SELECT
                COUNT(*) AS "totalMemories",

                COUNT(DISTINCT m.song_id) AS "totalSongs",

                COUNT(
                    DISTINCT (
                        TRIM(m.place_name),
                        NULLIF(TRIM(m.address), '')
                    )
                ) FILTER (
                    WHERE NULLIF(TRIM(m.place_name), '') IS NOT NULL
                ) AS "totalPlaces"

            FROM memories m

            WHERE m.user_id = :userId
            AND m.visited_at >= :startDate
            AND m.visited_at < :endDate
            """, nativeQuery = true)
    SoundtrackTotals findSoundtrackTotals(
            @Param("userId") UUID userId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate
    );

    // Life Soundtrack 음악 TOP 5
    @Query(value = """
            SELECT
                CAST(s.provider AS TEXT) AS provider,
                s.provider_song_id AS "providerSongId",
                s.title AS title,
                s.artist AS artist,
                s.album_image AS "albumImage",
                COUNT(*) AS "memoryCount"

            FROM memories m

            JOIN songs s
                ON s.id = m.song_id

            WHERE m.user_id = :userId
            AND m.visited_at >= :startDate
            AND m.visited_at < :endDate

            GROUP BY
                s.id,
                s.provider,
                s.provider_song_id,
                s.title,
                s.artist,
                s.album_image

            ORDER BY
                COUNT(*) DESC,
                s.id ASC

            LIMIT 5
            """, nativeQuery = true)
    List<SoundtrackSong> findTopSoundtrackSongs(
            @Param("userId") UUID userId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate
    );

    // Life Soundtrack 아티스트 TOP 5
    @Query(value = """
            SELECT
                TRIM(s.artist) AS artist,
                COUNT(*) AS "memoryCount"

            FROM memories m

            JOIN songs s
                ON s.id = m.song_id

            WHERE m.user_id = :userId
            AND m.visited_at >= :startDate
            AND m.visited_at < :endDate
            AND NULLIF(TRIM(s.artist), '') IS NOT NULL

            GROUP BY TRIM(s.artist)

            ORDER BY
                COUNT(*) DESC,
                TRIM(s.artist) ASC

            LIMIT 5
            """, nativeQuery = true)
    List<SoundtrackArtist> findTopSoundtrackArtists(
            @Param("userId") UUID userId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate
    );

    // Life Soundtrack 장소 TOP 5
    @Query(value = """
            SELECT
                TRIM(m.place_name) AS "placeName",
                NULLIF(TRIM(m.address), '') AS address,
                COUNT(*) AS "memoryCount"

            FROM memories m

            WHERE m.user_id = :userId
            AND m.visited_at >= :startDate
            AND m.visited_at < :endDate
            AND NULLIF(TRIM(m.place_name), '') IS NOT NULL

            GROUP BY
                TRIM(m.place_name),
                NULLIF(TRIM(m.address), '')

            ORDER BY
                COUNT(*) DESC,
                TRIM(m.place_name) ASC,
                NULLIF(TRIM(m.address), '') ASC

            LIMIT 5
            """, nativeQuery = true)
    List<SoundtrackPlace> findTopSoundtrackPlaces(
            @Param("userId") UUID userId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate
    );

    // 연간 결산의 월별 추억 개수 조회
    @Query(value = """
            SELECT
                TO_CHAR(
                    m.visited_at AT TIME ZONE 'Asia/Seoul',
                    'YYYY-MM-01'
                ) AS "date",
                COUNT(*) AS "memoryCount"

            FROM memories m

            WHERE m.user_id = :userId
            AND m.visited_at >= :startDate
            AND m.visited_at < :endDate

            GROUP BY 1
            ORDER BY 1 ASC
            """, nativeQuery = true)
    List<CalendarDay> findCalendarMonths(
            @Param("userId") UUID userId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate
    );

    // Memory Recall - 과거 같은 날짜의 추억 조회
    @Query(value = """
            SELECT m.*

            FROM memories m

            WHERE m.user_id = :userId
            AND m.visited_at < :startOfYear

            AND EXTRACT(
                MONTH FROM (
                    m.visited_at AT TIME ZONE 'Asia/Seoul'
                )
            ) = :month

            AND EXTRACT(
                DAY FROM (
                    m.visited_at AT TIME ZONE 'Asia/Seoul'
                )
            ) = :day

            ORDER BY
                m.visited_at DESC,
                m.id DESC

            LIMIT 20
            """, nativeQuery = true)
    List<Memory> findOnThisDayMemories(
            @Param("userId") UUID userId,
            @Param("month") int month,
            @Param("day") int day,
            @Param("startOfYear") OffsetDateTime startOfYear
    );

    // Memory Recall - 과거 추억 무작위 조회
    @Query(value = """
            SELECT m.*

            FROM memories m

            WHERE m.user_id = :userId
            AND m.visited_at < :startOfToday

            ORDER BY RANDOM()

            LIMIT 1
            """, nativeQuery = true)
    List<Memory> findRandomMemory(
            @Param("userId") UUID userId,
            @Param("startOfToday") OffsetDateTime startOfToday
    );

    // 캘린더 및 기간별 조회 결과
    interface CalendarDay {

        String getDate();

        Long getMemoryCount();
    }

    // 지도 및 반경 검색 조회 결과
    interface MemoryMapResult {

        UUID getId();

        String getPlaceName();

        Double getLatitude();

        Double getLongitude();

        String getTitle();

        String getArtist();

        String getAlbumImage();

        Double getDistanceMeters();
    }

    // Life Soundtrack 기본 통계 조회 결과
    interface SoundtrackTotals {

        Long getTotalMemories();

        Long getTotalSongs();

        Long getTotalPlaces();
    }

    // Life Soundtrack 음악 조회 결과
    interface SoundtrackSong {

        String getProvider();

        String getProviderSongId();

        String getTitle();

        String getArtist();

        String getAlbumImage();

        Long getMemoryCount();
    }

    // Life Soundtrack 아티스트 조회 결과
    interface SoundtrackArtist {

        String getArtist();

        Long getMemoryCount();
    }

    // Life Soundtrack 장소 조회 결과
    interface SoundtrackPlace {

        String getPlaceName();

        String getAddress();

        Long getMemoryCount();
    }
}
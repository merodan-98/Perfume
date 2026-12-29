package com.perfume.perfume_api.memory.service;

import com.perfume.perfume_api.common.enums.MusicProvider;

import com.perfume.perfume_api.exception.UserNotFoundException;

import com.perfume.perfume_api.memory.dto.LifeSoundtrackResponse;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.PlaceSoundtrackResponse;

import com.perfume.perfume_api.memory.entity.Memory;
import com.perfume.perfume_api.memory.repository.MemoryRepository;

import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MemoryInsightService {

    private static final ZoneId SEARCH_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final int MAX_SOUNDTRACK_LIMIT = 100;

    private final MemoryRepository memoryRepository;

    private final UserRepository userRepository;

    public MemoryInsightService(
            MemoryRepository memoryRepository,
            UserRepository userRepository
    ) {

        this.memoryRepository = memoryRepository;
        this.userRepository = userRepository;
    }

    // Place Soundtrack - 장소별 추억 음악 모음
    @Transactional(readOnly = true)
    public List<PlaceSoundtrackResponse> getPlaceSoundtrack(
            String placeName,
            String address,
            int limit,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        if (placeName == null
                || placeName.isBlank()
                || placeName.strip().length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "장소명은 필수이며 255자 이하여야 합니다."
            );
        }

        if (address != null
                && (address.isBlank()
                || address.strip().length() > 1000)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "주소는 공백일 수 없으며 1000자 이하여야 합니다."
            );
        }

        if (limit < 1 || limit > MAX_SOUNDTRACK_LIMIT) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 개수는 1 이상 "
                            + MAX_SOUNDTRACK_LIMIT
                            + " 이하여야 합니다."
            );
        }

        return memoryRepository.findPlaceSoundtrack(
                user.getId(),
                placeName.strip(),
                address == null ? "" : address.strip(),
                PageRequest.of(0, limit)
        );
    }

    // Life Soundtrack - 월간 및 연간 결산
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public LifeSoundtrackResponse getLifeSoundtrack(
            int year,
            Integer month,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        // 연도 검증
        if (year < 1 || year > 9999) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "올바른 연도를 입력해 주세요."
            );
        }

        // 월 검증
        if (month != null && (month < 1 || month > 12)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "월은 1월부터 12월 사이여야 합니다."
            );
        }

        // month가 없으면 연간 결산
        boolean yearly = month == null;

        LocalDate start = LocalDate.of(
                year,
                yearly ? 1 : month,
                1
        );

        LocalDate end = yearly
                ? start.plusYears(1)
                : start.plusMonths(1);

        OffsetDateTime startDate = start
                .atStartOfDay(SEARCH_ZONE)
                .toOffsetDateTime();

        OffsetDateTime endDate = end
                .atStartOfDay(SEARCH_ZONE)
                .toOffsetDateTime();

        UUID userId = user.getId();

        // 전체 추억, 음악, 장소 개수
        MemoryRepository.SoundtrackTotals totals =
                memoryRepository.findSoundtrackTotals(
                        userId,
                        startDate,
                        endDate
                );

        // 음악 TOP 5
        List<LifeSoundtrackResponse.SongSummary> topSongs =
                memoryRepository
                        .findTopSoundtrackSongs(
                                userId,
                                startDate,
                                endDate
                        )
                        .stream()
                        .map(song ->
                                new LifeSoundtrackResponse.SongSummary(
                                        MusicProvider.valueOf(
                                                song.getProvider()
                                        ),
                                        song.getProviderSongId(),
                                        song.getTitle(),
                                        song.getArtist(),
                                        song.getAlbumImage(),
                                        song.getMemoryCount()
                                )
                        )
                        .toList();

        // 아티스트 TOP 5
        List<LifeSoundtrackResponse.ArtistSummary> topArtists =
                memoryRepository
                        .findTopSoundtrackArtists(
                                userId,
                                startDate,
                                endDate
                        )
                        .stream()
                        .map(artist ->
                                new LifeSoundtrackResponse.ArtistSummary(
                                        artist.getArtist(),
                                        artist.getMemoryCount()
                                )
                        )
                        .toList();

        // 장소 TOP 5
        List<LifeSoundtrackResponse.PlaceSummary> topPlaces =
                memoryRepository
                        .findTopSoundtrackPlaces(
                                userId,
                                startDate,
                                endDate
                        )
                        .stream()
                        .map(place ->
                                new LifeSoundtrackResponse.PlaceSummary(
                                        place.getPlaceName(),
                                        place.getAddress(),
                                        place.getMemoryCount()
                                )
                        )
                        .toList();

        // 연간 결산은 월별, 월간 결산은 일별 집계
        List<MemoryRepository.CalendarDay> periodResults =
                yearly
                        ? memoryRepository.findCalendarMonths(
                                userId,
                                startDate,
                                endDate
                        )
                        : memoryRepository.findCalendarDays(
                                userId,
                                startDate,
                                endDate
                        );

        Map<LocalDate, Long> periodCounts =
                new HashMap<>();

        for (MemoryRepository.CalendarDay result : periodResults) {

            periodCounts.put(
                    LocalDate.parse(result.getDate()),
                    result.getMemoryCount()
            );
        }

        // 기록이 없는 날짜 또는 월도 0으로 반환
        List<LifeSoundtrackResponse.PeriodSummary> timeline =
                new ArrayList<>();

        for (
                LocalDate current = start;
                current.isBefore(end);
                current = yearly
                        ? current.plusMonths(1)
                        : current.plusDays(1)
        ) {

            timeline.add(
                    new LifeSoundtrackResponse.PeriodSummary(
                            current,
                            periodCounts.getOrDefault(current, 0L)
                    )
            );
        }

        return new LifeSoundtrackResponse(
                year,
                month,
                totals.getTotalMemories(),
                totals.getTotalSongs(),
                totals.getTotalPlaces(),
                topSongs,
                topArtists,
                topPlaces,
                timeline
        );
    }

    // Memory Recall - 추억 다시 만나기
    @Transactional(readOnly = true)
    public List<MemoryResponse> getRecall(
            String type,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        // 추억 회상 방식 검증
        if (!"onThisDay".equals(type)
                && !"random".equals(type)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "지원하지 않는 추억 회상 방식입니다."
            );
        }

        // 한국 시간 기준 오늘 날짜
        LocalDate today = LocalDate.now(SEARCH_ZONE);

        List<Memory> memories;

        if ("onThisDay".equals(type)) {

            // 올해 이전의 추억만 조회
            OffsetDateTime startOfYear = today
                    .withDayOfYear(1)
                    .atStartOfDay(SEARCH_ZONE)
                    .toOffsetDateTime();

            memories = memoryRepository
                    .findOnThisDayMemories(
                            user.getId(),
                            today.getMonthValue(),
                            today.getDayOfMonth(),
                            startOfYear
                    );

        } else {

            // 오늘 이전의 추억 중 무작위 조회
            OffsetDateTime startOfToday = today
                    .atStartOfDay(SEARCH_ZONE)
                    .toOffsetDateTime();

            memories = memoryRepository
                    .findRandomMemory(
                            user.getId(),
                            startOfToday
                    );
        }

        return memories.stream()
                .map(MemoryResponse::from)
                .toList();
    }
}
package com.perfume.perfume_api.memory.service.impl;

import com.perfume.perfume_api.common.enums.MusicProvider;

import com.perfume.perfume_api.exception.ResourceNotFoundException;
import com.perfume.perfume_api.exception.UserNotFoundException;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.dto.MemorySearchRequest;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;
import com.perfume.perfume_api.memory.dto.MemoryCalendarResponse;
import com.perfume.perfume_api.memory.dto.MemoryMapResponse;
import com.perfume.perfume_api.memory.dto.PlaceSoundtrackResponse;
import com.perfume.perfume_api.memory.dto.LifeSoundtrackResponse;

import com.perfume.perfume_api.memory.entity.Memory;
import com.perfume.perfume_api.memory.entity.MemoryPhoto;
import com.perfume.perfume_api.memory.repository.MemoryPhotoRepository;
import com.perfume.perfume_api.memory.repository.MemoryRepository;
import com.perfume.perfume_api.memory.repository.MemoryRepository.MemoryMapResult;
import com.perfume.perfume_api.memory.service.MemoryService;

import com.perfume.perfume_api.song.entity.Song;
import com.perfume.perfume_api.song.service.SongService;

import com.perfume.perfume_api.storage.service.StorageDeletionService;

import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;
import com.perfume.perfume_api.user.deletion.repository.AccountDeletionJobRepository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class MemoryServiceImpl implements MemoryService {

    private static final ZoneId SEARCH_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final int MAX_MAP_LIMIT = 500;

    private static final int MAX_NEARBY_LIMIT = 100;

    private static final int MAX_SOUNDTRACK_LIMIT = 100;

    private static final double MAX_RADIUS_METERS = 50000.0;

    private final MemoryRepository memoryRepository;

    private final UserRepository userRepository;

    private final SongService songService;

    private final MemoryPhotoRepository memoryPhotoRepository;

    private final StorageDeletionService storageDeletionService;

    private final AccountDeletionJobRepository
            accountDeletionJobRepository;

    public MemoryServiceImpl(
            MemoryRepository memoryRepository,
            UserRepository userRepository,
            SongService songService,
            MemoryPhotoRepository memoryPhotoRepository,
            StorageDeletionService storageDeletionService,
            AccountDeletionJobRepository accountDeletionJobRepository
    ) {

        this.memoryRepository = memoryRepository;
        this.userRepository = userRepository;
        this.songService = songService;
        this.memoryPhotoRepository = memoryPhotoRepository;
        this.storageDeletionService = storageDeletionService;
        this.accountDeletionJobRepository =
                accountDeletionJobRepository;
    }

    // 추억 생성
    @Override
    @Transactional
    public MemoryResponse createMemory(
            MemoryRequest request,
            String firebaseUid
    ) {

        User user = lockActiveUser(firebaseUid);

        Song song = songService.findOrCreate(
                request.getProvider(),
                request.getProviderSongId(),
                request.getTitle(),
                request.getArtist(),
                request.getAlbum(),
                request.getAlbumImage(),
                request.getPreviewUrl(),
                request.getDuration()
        );

        Memory memory = Memory.builder()
                .user(user)
                .song(song)
                .memo(request.getMemo())
                .placeName(request.getPlaceName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .visitedAt(request.getVisitedAt())
                .build();

        Memory savedMemory =
                memoryRepository.save(memory);

        return MemoryResponse.from(savedMemory);
    }

    // 추억 목록 검색 및 페이지네이션
    @Override
    @Transactional(readOnly = true)
    public MemoryPageResponse getMemories(
            MemorySearchRequest request,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        validateSearchRequest(request);

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                createSort(request.getSort())
        );

        Specification<Memory> specification =
                createSearchSpecification(
                        request,
                        user.getId()
                );

        Page<MemoryResponse> memoryPage =
                memoryRepository
                        .findAll(specification, pageable)
                        .map(MemoryResponse::from);

        return MemoryPageResponse.from(memoryPage);
    }

    // 추억 상세 조회
    @Override
    @Transactional(readOnly = true)
    public MemoryResponse getMemory(
            UUID id,
            String firebaseUid
    ) {

        userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUid(
                        id,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        return MemoryResponse.from(memory);
    }

    // 추억 수정
    @Override
    @Transactional
    public MemoryResponse updateMemory(
            UUID id,
            MemoryUpdateRequest request,
            String firebaseUid
    ) {

        lockActiveUser(firebaseUid);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        id,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        memory.setMemo(request.getMemo());
        memory.setPlaceName(request.getPlaceName());
        memory.setAddress(request.getAddress());
        memory.setLatitude(request.getLatitude());
        memory.setLongitude(request.getLongitude());
        memory.setVisitedAt(request.getVisitedAt());

        memoryRepository.flush();

        return MemoryResponse.from(memory);
    }

    // 즐겨찾기 변경
    @Override
    @Transactional
    public MemoryResponse updateFavorite(
            UUID id,
            boolean favorite,
            String firebaseUid
    ) {

        lockActiveUser(firebaseUid);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        id,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        memory.setFavorite(favorite);

        memoryRepository.flush();

        return MemoryResponse.from(memory);
    }

    // 캘린더 조회
    @Override
    @Transactional(readOnly = true)
    public List<MemoryCalendarResponse> getCalendar(
            int year,
            int month,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        if (year < 1 || year > 9999 ||
                month < 1 || month > 12) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "올바른 연도와 월을 입력해 주세요."
            );
        }

        YearMonth yearMonth = YearMonth.of(year, month);

        OffsetDateTime startDate = yearMonth
                .atDay(1)
                .atStartOfDay(SEARCH_ZONE)
                .toOffsetDateTime();

        OffsetDateTime endDate = yearMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay(SEARCH_ZONE)
                .toOffsetDateTime();

        return memoryRepository
                .findCalendarDays(
                        user.getId(),
                        startDate,
                        endDate
                )
                .stream()
                .map(day ->
                        new MemoryCalendarResponse(
                                LocalDate.parse(day.getDate()),
                                day.getMemoryCount()
                        )
                )
                .toList();
    }

    // 지도 영역 내 추억 조회
    @Override
    @Transactional(readOnly = true)
    public List<MemoryMapResponse> getMapMemories(
            double south,
            double north,
            double west,
            double east,
            int limit,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        validateCoordinates(south, west);
        validateCoordinates(north, east);

        if (south > north) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "지도 위도 범위가 올바르지 않습니다."
            );
        }

        validateLimit(limit, MAX_MAP_LIMIT);

        return memoryRepository
                .findMapMemories(
                        user.getId(),
                        south,
                        north,
                        west,
                        east,
                        limit
                )
                .stream()
                .map(this::toMapResponse)
                .toList();
    }

    // 현재 위치 주변 추억 조회
    @Override
    @Transactional(readOnly = true)
    public List<MemoryMapResponse> getNearbyMemories(
            double latitude,
            double longitude,
            double radiusMeters,
            int limit,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        validateCoordinates(latitude, longitude);

        if (!Double.isFinite(radiusMeters)
                || radiusMeters <= 0
                || radiusMeters > MAX_RADIUS_METERS) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "검색 반경은 0m 초과 50000m 이하여야 합니다."
            );
        }

        validateLimit(limit, MAX_NEARBY_LIMIT);

        return memoryRepository
                .findNearbyMemories(
                        user.getId(),
                        latitude,
                        longitude,
                        radiusMeters,
                        limit
                )
                .stream()
                .map(this::toMapResponse)
                .toList();
    }

    // 장소별 추억 음악 모음
    @Override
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

        validateLimit(limit, MAX_SOUNDTRACK_LIMIT);

        return memoryRepository.findPlaceSoundtrack(
                user.getId(),
                placeName.strip(),
                address == null ? "" : address.strip(),
                PageRequest.of(0, limit)
        );
    }

    // Life Soundtrack 월간 및 연간 결산
    @Override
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

        // 연도 및 월 검증
        if (year < 1 || year > 9999) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "올바른 연도를 입력해 주세요."
            );
        }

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
    @Override
    @Transactional(readOnly = true)
    public List<MemoryResponse> getRecall(
            String type,
            String firebaseUid
    ) {

        User user = userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        // 지원하는 추억 회상 방식 검증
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

    // 추억 삭제
    @Override
    @Transactional
    public void deleteMemory(
            UUID id,
            String firebaseUid
    ) {

        lockActiveUser(firebaseUid);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        id,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        List<MemoryPhoto> photos =
                memoryPhotoRepository
                        .findAllByMemoryIdOrderBySortOrderAsc(id);

        // Storage 삭제 작업 등록
        for (MemoryPhoto photo : photos) {

            storageDeletionService.enqueue(
                    photo.getObjectPath()
            );
        }

        // 연결된 사진 정보 삭제
        if (!photos.isEmpty()) {

            memoryPhotoRepository.deleteAll(photos);
            memoryPhotoRepository.flush();
        }

        memoryRepository.delete(memory);
        memoryRepository.flush();
    }

    // 검색 조건 검증
    private void validateSearchRequest(
            MemorySearchRequest request
    ) {

        if ((request.getProvider() == null)
                != (request.getProviderSongId() == null)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "음악 제공자와 음악 ID는 함께 입력해야 합니다."
            );
        }

        if (request.getProviderSongId() != null
                && request.getProviderSongId().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "음악 ID는 공백일 수 없습니다."
            );
        }

        if (request.getPlaceName() != null
                && request.getPlaceName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "장소명은 공백일 수 없습니다."
            );
        }

        if (request.getAddress() != null
                && request.getAddress().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "주소는 공백일 수 없습니다."
            );
        }

        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getStartDate()
                        .isAfter(request.getEndDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "시작 날짜는 종료 날짜보다 늦을 수 없습니다."
            );
        }

        long offset =
                (long) request.getPage() * request.getSize();

        if (offset > Integer.MAX_VALUE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 가능한 페이지 범위를 초과했습니다."
            );
        }

        if ((request.getStartDate() != null
                && (request.getStartDate().getYear() < 1
                || request.getStartDate().getYear() > 9999))
                || (request.getEndDate() != null
                && (request.getEndDate().getYear() < 1
                || request.getEndDate().getYear() > 9999))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "지원하지 않는 날짜 범위입니다."
            );
        }
    }

    // 위도 및 경도 검증
    private void validateCoordinates(
            double latitude,
            double longitude
    ) {

        if (!Double.isFinite(latitude)
                || latitude < -90.0
                || latitude > 90.0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "위도는 -90 이상 90 이하여야 합니다."
            );
        }

        if (!Double.isFinite(longitude)
                || longitude < -180.0
                || longitude > 180.0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "경도는 -180 이상 180 이하여야 합니다."
            );
        }
    }

    // 최대 조회 개수 검증
    private void validateLimit(
            int limit,
            int maxLimit
    ) {

        if (limit < 1 || limit > maxLimit) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 개수는 1 이상 "
                            + maxLimit
                            + " 이하여야 합니다."
            );
        }
    }

    // 정렬 기준 생성
    private Sort createSort(String sort) {

        String sortValue = sort == null
                ? "visitedDesc"
                : sort;

        return switch (sortValue) {

            case "visitedDesc" -> Sort.by(
                    Sort.Direction.DESC,
                    "visitedAt",
                    "id"
            );

            case "visitedAsc" -> Sort.by(
                    Sort.Direction.ASC,
                    "visitedAt",
                    "id"
            );

            case "createdDesc" -> Sort.by(
                    Sort.Direction.DESC,
                    "createdAt",
                    "id"
            );

            case "createdAsc" -> Sort.by(
                    Sort.Direction.ASC,
                    "createdAt",
                    "id"
            );

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "지원하지 않는 정렬 방식입니다."
            );
        };
    }

    // 동적 검색 조건 생성
    private Specification<Memory> createSearchSpecification(
            MemorySearchRequest request,
            UUID userId
    ) {

        return (root, query, cb) -> {

            List<Predicate> predicates =
                    new ArrayList<>();

            // 사용자 소유권 조건
            predicates.add(
                    cb.equal(
                            root.get("user").get("id"),
                            userId
                    )
            );

            // 실제 데이터 조회 시 음악 정보 함께 조회
            if (query != null
                    && Memory.class.equals(
                            query.getResultType()
                    )) {

                root.fetch("song", JoinType.INNER);
            }

            boolean hasKeyword =
                    request.getKeyword() != null
                    && !request.getKeyword().isBlank();

            boolean hasSongFilter =
                    request.getProvider() != null;

            // 음악 및 키워드 검색
            if (hasKeyword || hasSongFilter) {

                Join<Memory, Song> song =
                        root.join("song", JoinType.INNER);

                if (hasSongFilter) {

                    predicates.add(
                            cb.equal(
                                    song.get("provider"),
                                    request.getProvider()
                            )
                    );

                    predicates.add(
                            cb.equal(
                                    song.get("providerSongId"),
                                    request.getProviderSongId().strip()
                            )
                    );
                }

                if (hasKeyword) {

                    String keyword =
                            createLikePattern(
                                    request.getKeyword()
                            );

                    predicates.add(
                            cb.or(
                                    cb.like(
                                            cb.lower(song.get("title")),
                                            keyword,
                                            '\\'
                                    ),
                                    cb.like(
                                            cb.lower(song.get("artist")),
                                            keyword,
                                            '\\'
                                    ),
                                    cb.like(
                                            cb.lower(song.get("album")),
                                            keyword,
                                            '\\'
                                    ),
                                    cb.like(
                                            cb.lower(root.get("placeName")),
                                            keyword,
                                            '\\'
                                    ),
                                    cb.like(
                                            cb.lower(root.get("address")),
                                            keyword,
                                            '\\'
                                    ),
                                    cb.like(
                                            cb.lower(root.get("memo")),
                                            keyword,
                                            '\\'
                                    )
                            )
                    );
                }
            }

            // 장소명 필터
            if (request.getPlaceName() != null) {

                predicates.add(
                        cb.equal(
                                cb.trim(root.<String>get("placeName")),
                                request.getPlaceName().strip()
                        )
                );
            }

            // 주소 필터
            if (request.getAddress() != null) {

                predicates.add(
                        cb.equal(
                                cb.trim(root.<String>get("address")),
                                request.getAddress().strip()
                        )
                );
            }

            // 방문 시작 날짜 필터
            if (request.getStartDate() != null) {

                OffsetDateTime startDate =
                        request.getStartDate()
                                .atStartOfDay(SEARCH_ZONE)
                                .toOffsetDateTime();

                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.<OffsetDateTime>get("visitedAt"),
                                startDate
                        )
                );
            }

            // 방문 종료 날짜 필터
            if (request.getEndDate() != null) {

                OffsetDateTime endDate =
                        request.getEndDate()
                                .plusDays(1)
                                .atStartOfDay(SEARCH_ZONE)
                                .toOffsetDateTime();

                predicates.add(
                        cb.lessThan(
                                root.<OffsetDateTime>get("visitedAt"),
                                endDate
                        )
                );
            }

            // 즐겨찾기 필터
            if (request.getFavorite() != null) {

                predicates.add(
                        cb.equal(
                                root.get("favorite"),
                                request.getFavorite()
                        )
                );
            }

            // 사진 존재 여부 필터
            if (request.getHasPhoto() != null) {

                Subquery<Integer> subquery =
                        query.subquery(Integer.class);

                Root<MemoryPhoto> photoRoot =
                        subquery.from(MemoryPhoto.class);

                subquery.select(cb.literal(1));

                subquery.where(
                        cb.equal(
                                photoRoot.get("memory").get("id"),
                                root.get("id")
                        )
                );

                Predicate exists = cb.exists(subquery);

                predicates.add(
                        request.getHasPhoto()
                                ? exists
                                : cb.not(exists)
                );
            }

            return cb.and(
                    predicates.toArray(Predicate[]::new)
            );
        };
    }

    // LIKE 검색 특수문자 처리
    private String createLikePattern(String keyword) {

        String escapedKeyword = keyword
                .strip()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");

        return "%" + escapedKeyword + "%";
    }

    // 사용자 잠금 및 탈퇴 여부 확인
    private User lockActiveUser(String firebaseUid) {

        Optional<User> optionalUser =
                userRepository
                        .findByFirebaseUidForUpdate(firebaseUid);

        if (accountDeletionJobRepository
                .existsByFirebaseUid(firebaseUid)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "회원 탈퇴가 진행 중이거나 완료된 계정입니다."
            );
        }

        return optionalUser
                .orElseThrow(UserNotFoundException::new);
    }

    // 지도 조회 결과 변환
    private MemoryMapResponse toMapResponse(
            MemoryMapResult result
    ) {

        return new MemoryMapResponse(
                result.getId(),
                result.getPlaceName(),
                result.getLatitude(),
                result.getLongitude(),
                result.getTitle(),
                result.getArtist(),
                result.getAlbumImage(),
                result.getDistanceMeters()
        );
    }
}
package com.perfume.perfume_api.memory.controller;

import com.perfume.perfume_api.memory.dto.MemoryFavoriteRequest;
import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.dto.MemorySearchRequest;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;
import com.perfume.perfume_api.memory.dto.MemoryCalendarResponse;
import com.perfume.perfume_api.memory.dto.MemoryMapResponse;
import com.perfume.perfume_api.memory.dto.PlaceSoundtrackResponse;
import com.perfume.perfume_api.memory.dto.LifeSoundtrackResponse;

import com.perfume.perfume_api.memory.service.MemoryService;
import com.perfume.perfume_api.memory.service.MemoryQueryService;
import com.perfume.perfume_api.memory.service.MemoryInsightService;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService memoryService;

    private final MemoryQueryService memoryQueryService;

    private final MemoryInsightService memoryInsightService;

    public MemoryController(
            MemoryService memoryService,
            MemoryQueryService memoryQueryService,
            MemoryInsightService memoryInsightService
    ) {

        this.memoryService = memoryService;
        this.memoryQueryService = memoryQueryService;
        this.memoryInsightService = memoryInsightService;
    }

    // 추억 생성
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryResponse createMemory(
            @Valid @RequestBody MemoryRequest request,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryService.createMemory(
                request,
                firebaseUid
        );
    }

    // 추억 목록 검색 및 페이지네이션
    @GetMapping
    public MemoryPageResponse getMemories(
            @Valid @ParameterObject @ModelAttribute
            MemorySearchRequest request,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryQueryService.getMemories(
                request,
                firebaseUid
        );
    }

    // 추억 상세 조회
    @GetMapping("/{id}")
    public MemoryResponse getMemory(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryService.getMemory(
                id,
                firebaseUid
        );
    }

    // 추억 수정
    @PutMapping("/{id}")
    public MemoryResponse updateMemory(
            @PathVariable UUID id,
            @Valid @RequestBody MemoryUpdateRequest request,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryService.updateMemory(
                id,
                request,
                firebaseUid
        );
    }

    // 즐겨찾기 변경
    @PatchMapping("/{id}/favorite")
    public MemoryResponse updateFavorite(
            @PathVariable UUID id,
            @Valid @RequestBody MemoryFavoriteRequest request,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryService.updateFavorite(
                id,
                request.favorite(),
                firebaseUid
        );
    }

    // 캘린더 조회
    @GetMapping("/calendar")
    public List<MemoryCalendarResponse> getCalendar(
            @RequestParam int year,
            @RequestParam int month,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryQueryService.getCalendar(
                year,
                month,
                firebaseUid
        );
    }

    // 지도 영역 내 추억 조회
    @GetMapping("/map")
    public List<MemoryMapResponse> getMapMemories(
            @RequestParam double south,
            @RequestParam double north,
            @RequestParam double west,
            @RequestParam double east,
            @RequestParam(defaultValue = "200") int limit,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryQueryService.getMapMemories(
                south,
                north,
                west,
                east,
                limit,
                firebaseUid
        );
    }

    // 현재 위치 주변 추억 조회
    @GetMapping("/nearby")
    public List<MemoryMapResponse> getNearbyMemories(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "1000") double radiusMeters,
            @RequestParam(defaultValue = "20") int limit,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryQueryService.getNearbyMemories(
                latitude,
                longitude,
                radiusMeters,
                limit,
                firebaseUid
        );
    }

    // Place Soundtrack - 장소별 추억 음악 모음
    @GetMapping("/place-soundtrack")
    public List<PlaceSoundtrackResponse> getPlaceSoundtrack(
            @RequestParam String placeName,
            @RequestParam(required = false) String address,
            @RequestParam(defaultValue = "20") int limit,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryInsightService.getPlaceSoundtrack(
                placeName,
                address,
                limit,
                firebaseUid
        );
    }

    // Life Soundtrack - 월간 및 연간 결산
    @GetMapping("/life-soundtrack")
    public LifeSoundtrackResponse getLifeSoundtrack(
            @RequestParam int year,
            @RequestParam(required = false) Integer month,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryInsightService.getLifeSoundtrack(
                year,
                month,
                firebaseUid
        );
    }

    // Memory Recall - 추억 다시 만나기
    @GetMapping("/recall")
    public List<MemoryResponse> getRecall(
            @RequestParam String type,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryInsightService.getRecall(
                type,
                firebaseUid
        );
    }

    // 추억 삭제
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemory(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        memoryService.deleteMemory(
                id,
                firebaseUid
        );
    }
}
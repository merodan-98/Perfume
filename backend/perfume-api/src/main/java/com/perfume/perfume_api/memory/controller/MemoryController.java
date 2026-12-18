package com.perfume.perfume_api.memory.controller;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.dto.MemoryFavoriteRequest;
import com.perfume.perfume_api.memory.dto.MemorySearchRequest;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;
import com.perfume.perfume_api.memory.dto.MemoryCalendarResponse;

import com.perfume.perfume_api.memory.service.MemoryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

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

    public MemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    // 추억 생성
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryResponse createMemory(
            @Valid @RequestBody MemoryRequest request,
            Authentication authentication
    ) {

        return memoryService.createMemory(
                request,
                authentication.getName()
        );
    }

    // 추억 목록 검색 및 페이지네이션
    @GetMapping
    public MemoryPageResponse getMemories(
            @Valid @ParameterObject @ModelAttribute
            MemorySearchRequest request,
            Authentication authentication
    ) {

        return memoryService.getMemories(
                request,
                authentication.getName()
        );
    }

    // 캘린더 월별 조회
    @GetMapping("/calendar")
    public List<MemoryCalendarResponse> getCalendar(

            @RequestParam("year")
            @Min(value = 1, message = "연도는 1 이상이어야 합니다.")
            @Max(value = 9999, message = "연도는 9999 이하여야 합니다.")
            int year,

            @RequestParam("month")
            @Min(value = 1, message = "월은 1 이상이어야 합니다.")
            @Max(value = 12, message = "월은 12 이하여야 합니다.")
            int month,

            Authentication authentication
    ) {

        return memoryService.getCalendar(
                year,
                month,
                authentication.getName()
        );
    }

    // 추억 상세 조회
    @GetMapping("/{id}")
    public MemoryResponse getMemory(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        return memoryService.getMemory(
                id,
                authentication.getName()
        );
    }

    // 추억 수정
    @PutMapping("/{id}")
    public MemoryResponse updateMemory(
            @PathVariable UUID id,
            @Valid @RequestBody MemoryUpdateRequest request,
            Authentication authentication
    ) {

        return memoryService.updateMemory(
                id,
                request,
                authentication.getName()
        );
    }

    // 즐겨찾기 변경
    @PatchMapping("/{id}/favorite")
    public MemoryResponse updateFavorite(
            @PathVariable UUID id,
            @Valid @RequestBody MemoryFavoriteRequest request,
            Authentication authentication
    ) {

        return memoryService.updateFavorite(
                id,
                request.favorite(),
                authentication.getName()
        );
    }

    // 추억 삭제
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemory(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        memoryService.deleteMemory(
                id,
                authentication.getName()
        );
    }
}
package com.perfume.perfume_api.memory.controller;

import com.perfume.perfume_api.memory.dto.MemoryFavoriteRequest;
import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.dto.MemorySearchRequest;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;
import com.perfume.perfume_api.memory.service.MemoryService;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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

        String firebaseUid = authentication.getName();

        return memoryService.createMemory(
                request,
                firebaseUid
        );
    }

    // 추억 목록 검색 및 페이지네이션
    @GetMapping
    public MemoryPageResponse getMemories(
            @Valid
            @ParameterObject
            @ModelAttribute MemorySearchRequest request,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryService.getMemories(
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
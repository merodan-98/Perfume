package com.perfume.perfume_api.collection.controller;

import com.perfume.perfume_api.collection.dto.CollectionRequest;
import com.perfume.perfume_api.collection.dto.CollectionMemoryRequest;
import com.perfume.perfume_api.collection.dto.CollectionResponse;
import com.perfume.perfume_api.collection.service.CollectionService;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    // 컬렉션 생성
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionResponse createCollection(
            @Valid @RequestBody CollectionRequest request,
            Authentication authentication
    ) {

        return collectionService.createCollection(
                request,
                authentication.getName()
        );
    }

    // 컬렉션 목록 조회
    @GetMapping
    public List<CollectionResponse> getCollections(
            Authentication authentication
    ) {

        return collectionService.getCollections(
                authentication.getName()
        );
    }

    // 컬렉션 상세 조회
    @GetMapping("/{id}")
    public CollectionResponse getCollection(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        return collectionService.getCollection(
                id,
                authentication.getName()
        );
    }

    // 컬렉션 수정
    @PutMapping("/{id}")
    public CollectionResponse updateCollection(
            @PathVariable UUID id,
            @Valid @RequestBody CollectionRequest request,
            Authentication authentication
    ) {

        return collectionService.updateCollection(
                id,
                request,
                authentication.getName()
        );
    }

    // 컬렉션 삭제
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCollection(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        collectionService.deleteCollection(
                id,
                authentication.getName()
        );
    }

    // 컬렉션에 추억 추가
    @PostMapping("/{id}/memories")
    public CollectionResponse addMemories(
            @PathVariable UUID id,
            @Valid @RequestBody CollectionMemoryRequest request,
            Authentication authentication
    ) {

        return collectionService.addMemories(
                id,
                request,
                authentication.getName()
        );
    }

    // 컬렉션 내부 추억 목록 조회
    @GetMapping("/{id}/memories")
    public MemoryPageResponse getCollectionMemories(
            @PathVariable UUID id,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "페이지는 0 이상이어야 합니다.")
            int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
            @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.")
            int size,

            Authentication authentication
    ) {

        return collectionService.getCollectionMemories(
                id,
                page,
                size,
                authentication.getName()
        );
    }

    // 컬렉션에서 추억 제외
    @DeleteMapping("/{id}/memories/{memoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMemory(
            @PathVariable UUID id,
            @PathVariable UUID memoryId,
            Authentication authentication
    ) {

        collectionService.removeMemory(
                id,
                memoryId,
                authentication.getName()
        );
    }
}
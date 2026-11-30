package com.perfume.perfume_api.memory.controller;

import com.perfume.perfume_api.memory.dto.MemoryFavoriteRequest;
import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.service.MemoryService;
import jakarta.validation.Valid;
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

    @GetMapping
    public List<MemoryResponse> getMemories(
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return memoryService.getMemories(firebaseUid);
    }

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
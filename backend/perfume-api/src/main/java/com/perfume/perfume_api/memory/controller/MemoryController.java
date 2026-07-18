package com.perfume.perfume_api.memory.controller;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.service.MemoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
            @Valid @RequestBody MemoryRequest request
    ) {
        return memoryService.createMemory(request);
    }

    @GetMapping
    public List<MemoryResponse> getMemories(
            @RequestParam String firebaseUid
    ) {
        return memoryService.getMemories(firebaseUid);
    }

    @GetMapping("/{id}")
    public MemoryResponse getMemory(
            @PathVariable UUID id,
            @RequestParam String firebaseUid
    ) {
        return memoryService.getMemory(id, firebaseUid);
    }

    @PutMapping("/{id}")
    public MemoryResponse updateMemory(
            @PathVariable UUID id,
            @Valid @RequestBody MemoryUpdateRequest request
    ) {
        return memoryService.updateMemory(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemory(
            @PathVariable UUID id,
            @RequestParam String firebaseUid
    ) {
        memoryService.deleteMemory(id, firebaseUid);
    }
}
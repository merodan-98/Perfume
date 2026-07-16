package com.perfume.perfume_api.memory.controller;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.service.MemoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
            @RequestBody MemoryRequest request
    ) {
        return memoryService.createMemory(request);
    }

    @GetMapping
    public List<MemoryResponse> getMemories(
            @RequestParam String firebaseUid
    ) {
        return memoryService.getMemories(firebaseUid);
    }
}
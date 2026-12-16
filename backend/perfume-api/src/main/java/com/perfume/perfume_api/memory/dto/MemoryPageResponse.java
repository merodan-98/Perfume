package com.perfume.perfume_api.memory.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record MemoryPageResponse(

        List<MemoryResponse> content,

        int page,

        int size,

        long totalElements,

        int totalPages,

        boolean hasNext,

        boolean hasPrevious

) {

    public static MemoryPageResponse from(
            Page<MemoryResponse> memoryPage
    ) {

        return new MemoryPageResponse(
                memoryPage.getContent(),
                memoryPage.getNumber(),
                memoryPage.getSize(),
                memoryPage.getTotalElements(),
                memoryPage.getTotalPages(),
                memoryPage.hasNext(),
                memoryPage.hasPrevious()
        );
    }
}
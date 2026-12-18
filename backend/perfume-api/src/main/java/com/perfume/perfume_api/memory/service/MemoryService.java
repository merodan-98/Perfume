package com.perfume.perfume_api.memory.service;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.dto.MemorySearchRequest;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;
import com.perfume.perfume_api.memory.dto.MemoryCalendarResponse;

import java.util.List;
import java.util.UUID;

public interface MemoryService {

    MemoryResponse createMemory(
            MemoryRequest request,
            String firebaseUid
    );

    MemoryPageResponse getMemories(
            MemorySearchRequest request,
            String firebaseUid
    );

    MemoryResponse getMemory(
            UUID id,
            String firebaseUid
    );

    MemoryResponse updateMemory(
            UUID id,
            MemoryUpdateRequest request,
            String firebaseUid
    );

    MemoryResponse updateFavorite(
            UUID id,
            boolean favorite,
            String firebaseUid
    );

    List<MemoryCalendarResponse> getCalendar(
            int year,
            int month,
            String firebaseUid
    );

    void deleteMemory(
            UUID id,
            String firebaseUid
    );
}
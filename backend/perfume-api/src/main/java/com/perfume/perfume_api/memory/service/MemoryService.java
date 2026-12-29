package com.perfume.perfume_api.memory.service;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
import com.perfume.perfume_api.memory.dto.MemorySearchRequest;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;
import com.perfume.perfume_api.memory.dto.MemoryCalendarResponse;
import com.perfume.perfume_api.memory.dto.MemoryMapResponse;
import com.perfume.perfume_api.memory.dto.PlaceSoundtrackResponse;
import com.perfume.perfume_api.memory.dto.LifeSoundtrackResponse;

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

    List<MemoryMapResponse> getMapMemories(
            double south,
            double north,
            double west,
            double east,
            int limit,
            String firebaseUid
    );

    List<MemoryMapResponse> getNearbyMemories(
            double latitude,
            double longitude,
            double radiusMeters,
            int limit,
            String firebaseUid
    );

    List<PlaceSoundtrackResponse> getPlaceSoundtrack(
            String placeName,
            String address,
            int limit,
            String firebaseUid
    );

    LifeSoundtrackResponse getLifeSoundtrack(
            int year,
            Integer month,
            String firebaseUid
    );

    List<MemoryResponse> getRecall(
            String type,
            String firebaseUid
    );

    void deleteMemory(
            UUID id,
            String firebaseUid
    );
}
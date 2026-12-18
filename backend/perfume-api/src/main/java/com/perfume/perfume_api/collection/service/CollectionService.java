package com.perfume.perfume_api.collection.service;

import com.perfume.perfume_api.collection.dto.CollectionRequest;
import com.perfume.perfume_api.collection.dto.CollectionMemoryRequest;
import com.perfume.perfume_api.collection.dto.CollectionResponse;
import com.perfume.perfume_api.memory.dto.MemoryPageResponse;

import java.util.List;
import java.util.UUID;

public interface CollectionService {

    CollectionResponse createCollection(
            CollectionRequest request,
            String firebaseUid
    );

    List<CollectionResponse> getCollections(
            String firebaseUid
    );

    CollectionResponse getCollection(
            UUID id,
            String firebaseUid
    );

    CollectionResponse updateCollection(
            UUID id,
            CollectionRequest request,
            String firebaseUid
    );

    void deleteCollection(
            UUID id,
            String firebaseUid
    );

    CollectionResponse addMemories(
            UUID id,
            CollectionMemoryRequest request,
            String firebaseUid
    );

    MemoryPageResponse getCollectionMemories(
            UUID id,
            int page,
            int size,
            String firebaseUid
    );

    void removeMemory(
            UUID id,
            UUID memoryId,
            String firebaseUid
    );
}
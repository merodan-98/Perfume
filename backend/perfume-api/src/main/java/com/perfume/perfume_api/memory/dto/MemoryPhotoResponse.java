package com.perfume.perfume_api.memory.dto;

import java.time.Instant;
import java.util.UUID;

public record MemoryPhotoResponse(

        UUID id,

        UUID memoryId,

        String contentType,

        long fileSize,

        int sortOrder,

        Instant createdAt,

        String signedUrl

) {
}
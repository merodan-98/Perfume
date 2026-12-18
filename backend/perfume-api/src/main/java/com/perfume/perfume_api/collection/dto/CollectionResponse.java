package com.perfume.perfume_api.collection.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CollectionResponse(

        UUID id,

        String title,

        String description,

        long memoryCount,

        LocalDate startDate,

        LocalDate endDate,

        String coverImage,

        Instant createdAt,

        Instant updatedAt

) {
}
package com.perfume.perfume_api.memory.dto;

import java.util.UUID;

public record MemoryMapResponse(

        UUID id,

        String placeName,

        Double latitude,

        Double longitude,

        String title,

        String artist,

        String albumImage,

        Double distanceMeters

) {
}
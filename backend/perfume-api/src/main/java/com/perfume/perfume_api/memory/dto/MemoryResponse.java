package com.perfume.perfume_api.memory.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Builder
public class MemoryResponse {

    private UUID id;

    private MusicProvider provider;

    private String providerSongId;

    private String title;

    private String artist;

    private String album;

    private String albumImage;

    private String previewUrl;

    private Integer duration;

    private String memo;

    private String placeName;

    private String address;

    private Double latitude;

    private Double longitude;

    private OffsetDateTime visitedAt;

    private boolean favorite;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
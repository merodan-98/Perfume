package com.perfume.perfume_api.memory.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;
import com.perfume.perfume_api.memory.entity.Memory;
import com.perfume.perfume_api.song.entity.Song;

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

    // Entity -> DTO 변환
    public static MemoryResponse from(Memory memory) {

        Song song = memory.getSong();

        return MemoryResponse.builder()
                .id(memory.getId())
                .provider(song.getProvider())
                .providerSongId(song.getProviderSongId())
                .title(song.getTitle())
                .artist(song.getArtist())
                .album(song.getAlbum())
                .albumImage(song.getAlbumImage())
                .previewUrl(song.getPreviewUrl())
                .duration(song.getDuration())
                .memo(memory.getMemo())
                .placeName(memory.getPlaceName())
                .address(memory.getAddress())
                .latitude(memory.getLatitude())
                .longitude(memory.getLongitude())
                .visitedAt(memory.getVisitedAt())
                .favorite(memory.isFavorite())
                .createdAt(memory.getCreatedAt())
                .updatedAt(memory.getUpdatedAt())
                .build();
    }
}
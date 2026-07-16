package com.perfume.perfume_api.song.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SongSearchResponse {

    private String providerSongId;

    private MusicProvider provider;

    private String title;

    private String artist;

    private String album;

    private String albumImage;

    private String previewUrl;

    private Integer duration;
}
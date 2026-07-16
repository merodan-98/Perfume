package com.perfume.perfume_api.song.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItunesTrack {

    private Long trackId;

    private String trackName;

    private String artistName;

    private String collectionName;

    private String artworkUrl100;

    private String previewUrl;

    private Integer trackTimeMillis;

}
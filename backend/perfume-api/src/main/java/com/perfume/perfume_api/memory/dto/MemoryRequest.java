package com.perfume.perfume_api.memory.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemoryRequest {

    private String providerSongId;

    private MusicProvider provider;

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

    // 지금은 임시
    private String firebaseUid;

}
package com.perfume.perfume_api.memory.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;

public record PlaceSoundtrackResponse(

        MusicProvider provider,

        String providerSongId,

        String title,

        String artist,

        String albumImage,

        long memoryCount

) {
}
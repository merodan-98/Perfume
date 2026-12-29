package com.perfume.perfume_api.memory.dto;

import com.perfume.perfume_api.common.enums.MusicProvider;

import java.time.LocalDate;
import java.util.List;

public record LifeSoundtrackResponse(

        int year,

        Integer month,

        long totalMemories,

        long totalSongs,

        long totalPlaces,

        List<SongSummary> topSongs,

        List<ArtistSummary> topArtists,

        List<PlaceSummary> topPlaces,

        List<PeriodSummary> timeline

) {

    // 가장 많은 추억이 담긴 음악
    public record SongSummary(

            MusicProvider provider,

            String providerSongId,

            String title,

            String artist,

            String albumImage,

            long memoryCount

    ) {
    }

    // 가장 많이 기록한 아티스트
    public record ArtistSummary(

            String artist,

            long memoryCount

    ) {
    }

    // 가장 많은 추억을 남긴 장소
    public record PlaceSummary(

            String placeName,

            String address,

            long memoryCount

    ) {
    }

    // 기간별 추억 기록 개수
    public record PeriodSummary(

            LocalDate periodStart,

            long memoryCount

    ) {
    }
}
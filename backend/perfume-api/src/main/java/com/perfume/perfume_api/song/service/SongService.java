package com.perfume.perfume_api.song.service;

import com.perfume.perfume_api.common.enums.MusicProvider;
import com.perfume.perfume_api.song.dto.ItunesSearchResponse;
import com.perfume.perfume_api.song.dto.SongSearchResponse;
import com.perfume.perfume_api.song.entity.Song;
import com.perfume.perfume_api.song.external.ItunesService;
import com.perfume.perfume_api.song.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SongService {

    private final ItunesService itunesService;
    private final SongRepository songRepository;

    public SongService(
            ItunesService itunesService,
            SongRepository songRepository
    ) {
        this.itunesService = itunesService;
        this.songRepository = songRepository;
    }

    public List<SongSearchResponse> search(String keyword) {

        ItunesSearchResponse response = itunesService.search(keyword);

        if (response == null || response.getResults() == null) {
            return List.of();
        }

        return response.getResults()
                .stream()
                .map(track -> SongSearchResponse.builder()
                        .providerSongId(String.valueOf(track.getTrackId()))
                        .provider(MusicProvider.ITUNES)
                        .title(track.getTrackName())
                        .artist(track.getArtistName())
                        .album(track.getCollectionName())
                        .albumImage(track.getArtworkUrl100())
                        .previewUrl(track.getPreviewUrl())
                        .duration(track.getTrackTimeMillis())
                        .build())
                .toList();
    }

    @Transactional
    public Song findOrCreate(
            MusicProvider provider,
            String providerSongId,
            String title,
            String artist,
            String album,
            String albumImage,
            String previewUrl,
            Integer duration
    ) {
        return songRepository
                .findByProviderAndProviderSongId(provider, providerSongId)
                .orElseGet(() -> songRepository.save(
                        Song.builder()
                                .provider(provider)
                                .providerSongId(providerSongId)
                                .title(title)
                                .artist(artist)
                                .album(album)
                                .albumImage(albumImage)
                                .previewUrl(previewUrl)
                                .duration(duration)
                                .build()
                ));
    }
}
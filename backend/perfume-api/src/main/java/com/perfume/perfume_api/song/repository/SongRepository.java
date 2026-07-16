package com.perfume.perfume_api.song.repository;

import com.perfume.perfume_api.common.enums.MusicProvider;
import com.perfume.perfume_api.song.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SongRepository extends JpaRepository<Song, UUID> {

    Optional<Song> findByProviderAndProviderSongId(
            MusicProvider provider,
            String providerSongId
    );
}
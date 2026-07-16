package com.perfume.perfume_api.song.entity;

import com.perfume.perfume_api.common.enums.MusicProvider;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "songs",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_songs_provider_song",
                        columnNames = {"provider", "provider_song_id"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "provider_song_id", nullable = false, length = 100)
    private String providerSongId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MusicProvider provider;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 255)
    private String artist;

    @Column(length = 255)
    private String album;

    @Column(name = "album_image", columnDefinition = "TEXT")
    private String albumImage;

    @Column(name = "preview_url", columnDefinition = "TEXT")
    private String previewUrl;

    private Integer duration;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
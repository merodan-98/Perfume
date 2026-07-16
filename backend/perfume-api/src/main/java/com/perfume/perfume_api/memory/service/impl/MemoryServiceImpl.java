package com.perfume.perfume_api.memory.service.impl;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.entity.Memory;
import com.perfume.perfume_api.memory.repository.MemoryRepository;
import com.perfume.perfume_api.memory.service.MemoryService;
import com.perfume.perfume_api.song.entity.Song;
import com.perfume.perfume_api.song.service.SongService;
import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemoryServiceImpl implements MemoryService {

    private final MemoryRepository memoryRepository;
    private final UserRepository userRepository;
    private final SongService songService;

    public MemoryServiceImpl(
            MemoryRepository memoryRepository,
            UserRepository userRepository,
            SongService songService
    ) {
        this.memoryRepository = memoryRepository;
        this.userRepository = userRepository;
        this.songService = songService;
    }

    @Override
    @Transactional
    public MemoryResponse createMemory(MemoryRequest request) {

        User user = userRepository.findByFirebaseUid(request.getFirebaseUid())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        Song song = songService.findOrCreate(
                request.getProvider(),
                request.getProviderSongId(),
                request.getTitle(),
                request.getArtist(),
                request.getAlbum(),
                request.getAlbumImage(),
                request.getPreviewUrl(),
                request.getDuration()
        );

        Memory memory = Memory.builder()
                .user(user)
                .song(song)
                .memo(request.getMemo())
                .placeName(request.getPlaceName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();

        Memory savedMemory = memoryRepository.save(memory);

        return toResponse(savedMemory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemoryResponse> getMemories(String firebaseUid) {

        userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        return memoryRepository
                .findAllByUserFirebaseUidOrderByCreatedAtDesc(firebaseUid)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private MemoryResponse toResponse(Memory memory) {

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
                .createdAt(memory.getCreatedAt())
                .build();
    }
}
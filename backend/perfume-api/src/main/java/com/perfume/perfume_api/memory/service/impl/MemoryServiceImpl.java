package com.perfume.perfume_api.memory.service.impl;

import com.perfume.perfume_api.exception.ResourceNotFoundException;
import com.perfume.perfume_api.exception.UserNotFoundException;
import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;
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
import java.util.UUID;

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

    // 추억 등록
    @Override
    @Transactional
    public MemoryResponse createMemory(
            MemoryRequest request,
            String firebaseUid
    ) {

        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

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
                .visitedAt(request.getVisitedAt())
                .build();

        Memory savedMemory = memoryRepository.save(memory);

        return toResponse(savedMemory);
    }

    // 추억 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<MemoryResponse> getMemories(
            String firebaseUid
    ) {

        userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        return memoryRepository
                .findAllByUserFirebaseUidOrderByCreatedAtDesc(firebaseUid)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 추억 상세 조회
    @Override
    @Transactional(readOnly = true)
    public MemoryResponse getMemory(
            UUID id,
            String firebaseUid
    ) {

        userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUid(id, firebaseUid)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        return toResponse(memory);
    }

    // 추억 수정
    @Override
    @Transactional
    public MemoryResponse updateMemory(
            UUID id,
            MemoryUpdateRequest request,
            String firebaseUid
    ) {

        userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUid(id, firebaseUid)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        memory.setMemo(request.getMemo());
        memory.setPlaceName(request.getPlaceName());
        memory.setAddress(request.getAddress());
        memory.setLatitude(request.getLatitude());
        memory.setLongitude(request.getLongitude());
        memory.setVisitedAt(request.getVisitedAt());

        memoryRepository.flush();

        return toResponse(memory);
    }

    // 즐겨찾기 등록 및 해제
    @Override
    @Transactional
    public MemoryResponse updateFavorite(
            UUID id,
            boolean favorite,
            String firebaseUid
    ) {

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUid(id, firebaseUid)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        memory.setFavorite(favorite);

        memoryRepository.flush();

        return toResponse(memory);
    }

    // 추억 삭제
    @Override
    @Transactional
    public void deleteMemory(
            UUID id,
            String firebaseUid
    ) {

        userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUid(id, firebaseUid)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        memoryRepository.delete(memory);
    }

    // Entity -> DTO 변환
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
                .visitedAt(memory.getVisitedAt())
                .favorite(memory.isFavorite())
                .createdAt(memory.getCreatedAt())
                .updatedAt(memory.getUpdatedAt())
                .build();
    }
}
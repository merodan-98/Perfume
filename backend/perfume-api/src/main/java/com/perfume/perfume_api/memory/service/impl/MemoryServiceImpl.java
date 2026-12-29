package com.perfume.perfume_api.memory.service.impl;

import com.perfume.perfume_api.exception.ResourceNotFoundException;
import com.perfume.perfume_api.exception.UserNotFoundException;

import com.perfume.perfume_api.memory.dto.MemoryRequest;
import com.perfume.perfume_api.memory.dto.MemoryResponse;
import com.perfume.perfume_api.memory.dto.MemoryUpdateRequest;

import com.perfume.perfume_api.memory.entity.Memory;
import com.perfume.perfume_api.memory.entity.MemoryPhoto;

import com.perfume.perfume_api.memory.repository.MemoryPhotoRepository;
import com.perfume.perfume_api.memory.repository.MemoryRepository;

import com.perfume.perfume_api.memory.service.MemoryService;

import com.perfume.perfume_api.song.entity.Song;
import com.perfume.perfume_api.song.service.SongService;

import com.perfume.perfume_api.storage.service.StorageDeletionService;

import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;
import com.perfume.perfume_api.user.deletion.repository.AccountDeletionJobRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MemoryServiceImpl implements MemoryService {

    private final MemoryRepository memoryRepository;

    private final UserRepository userRepository;

    private final SongService songService;

    private final MemoryPhotoRepository memoryPhotoRepository;

    private final StorageDeletionService storageDeletionService;

    private final AccountDeletionJobRepository
            accountDeletionJobRepository;

    public MemoryServiceImpl(
            MemoryRepository memoryRepository,
            UserRepository userRepository,
            SongService songService,
            MemoryPhotoRepository memoryPhotoRepository,
            StorageDeletionService storageDeletionService,
            AccountDeletionJobRepository accountDeletionJobRepository
    ) {

        this.memoryRepository = memoryRepository;
        this.userRepository = userRepository;
        this.songService = songService;
        this.memoryPhotoRepository = memoryPhotoRepository;
        this.storageDeletionService = storageDeletionService;
        this.accountDeletionJobRepository =
                accountDeletionJobRepository;
    }

    // 추억 생성
    @Override
    @Transactional
    public MemoryResponse createMemory(
            MemoryRequest request,
            String firebaseUid
    ) {

        User user = lockActiveUser(firebaseUid);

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

        Memory savedMemory =
                memoryRepository.save(memory);

        return MemoryResponse.from(savedMemory);
    }

    // 추억 상세 조회
    @Override
    @Transactional(readOnly = true)
    public MemoryResponse getMemory(
            UUID id,
            String firebaseUid
    ) {

        userRepository
                .findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUid(
                        id,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        return MemoryResponse.from(memory);
    }

    // 추억 수정
    @Override
    @Transactional
    public MemoryResponse updateMemory(
            UUID id,
            MemoryUpdateRequest request,
            String firebaseUid
    ) {

        lockActiveUser(firebaseUid);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        id,
                        firebaseUid
                )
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

        return MemoryResponse.from(memory);
    }

    // 즐겨찾기 변경
    @Override
    @Transactional
    public MemoryResponse updateFavorite(
            UUID id,
            boolean favorite,
            String firebaseUid
    ) {

        lockActiveUser(firebaseUid);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        id,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        memory.setFavorite(favorite);

        memoryRepository.flush();

        return MemoryResponse.from(memory);
    }

    // 추억 삭제
    @Override
    @Transactional
    public void deleteMemory(
            UUID id,
            String firebaseUid
    ) {

        lockActiveUser(firebaseUid);

        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        id,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        // 연결된 사진 목록 조회
        List<MemoryPhoto> photos =
                memoryPhotoRepository
                        .findAllByMemoryIdOrderBySortOrderAsc(id);

        // Storage 삭제 작업 등록
        for (MemoryPhoto photo : photos) {

            storageDeletionService.enqueue(
                    photo.getObjectPath()
            );
        }

        // 연결된 사진 정보 삭제
        if (!photos.isEmpty()) {

            memoryPhotoRepository.deleteAll(photos);
            memoryPhotoRepository.flush();
        }

        // 추억 삭제
        memoryRepository.delete(memory);
        memoryRepository.flush();
    }

    // 사용자 잠금 및 탈퇴 여부 확인
    private User lockActiveUser(String firebaseUid) {

        Optional<User> optionalUser =
                userRepository
                        .findByFirebaseUidForUpdate(firebaseUid);

        if (accountDeletionJobRepository
                .existsByFirebaseUid(firebaseUid)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "회원 탈퇴가 진행 중이거나 완료된 계정입니다."
            );
        }

        return optionalUser
                .orElseThrow(UserNotFoundException::new);
    }
}
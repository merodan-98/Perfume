package com.perfume.perfume_api.memory.service;

import com.perfume.perfume_api.exception.ResourceNotFoundException;
import com.perfume.perfume_api.exception.UserNotFoundException;
import com.perfume.perfume_api.memory.dto.MemoryPhotoResponse;
import com.perfume.perfume_api.memory.entity.Memory;
import com.perfume.perfume_api.memory.entity.MemoryPhoto;
import com.perfume.perfume_api.memory.repository.MemoryPhotoRepository;
import com.perfume.perfume_api.memory.repository.MemoryRepository;
import com.perfume.perfume_api.storage.SupabaseStorageService;
import com.perfume.perfume_api.storage.service.StorageDeletionService;
import com.perfume.perfume_api.user.repository.UserRepository;
import com.perfume.perfume_api.user.deletion.repository.AccountDeletionJobRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemoryPhotoService {

    private static final int MAX_PHOTO_COUNT = 3;

    private static final long MAX_FILE_SIZE =
            5 * 1024 * 1024L;

    private final MemoryRepository memoryRepository;

    private final MemoryPhotoRepository memoryPhotoRepository;

    private final SupabaseStorageService storageService;

    private final StorageDeletionService storageDeletionService;

    private final UserRepository userRepository;

    private final AccountDeletionJobRepository
            accountDeletionJobRepository;

    // 사진 업로드
    @Transactional
    public MemoryPhotoResponse uploadPhoto(
            UUID memoryId,
            MultipartFile file,
            String firebaseUid
    ) {

        // 사용자 잠금 및 탈퇴 여부 확인
        lockActiveUser(firebaseUid);

        // 추억 소유권 확인 및 잠금
        Memory memory = memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        memoryId,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        // 파일 검증
        byte[] fileBytes = readFile(file);

        String contentType = detectContentType(fileBytes);

        // 기존 사진 확인
        List<MemoryPhoto> photos = memoryPhotoRepository
                .findAllByMemoryIdOrderBySortOrderAsc(memoryId);

        if (photos.size() >= MAX_PHOTO_COUNT) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "사진은 추억당 최대 3장까지 등록할 수 있습니다."
            );
        }

        int sortOrder = findAvailableOrder(photos);

        // 파일 확장자 결정
        String extension = switch (contentType) {

            case "image/jpeg" -> ".jpg";

            case "image/png" -> ".png";

            case "image/webp" -> ".webp";

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "지원하지 않는 이미지 형식입니다."
            );
        };

        // Storage 저장 경로 생성
        String objectPath =
                memory.getUser().getId()
                        + "/"
                        + memoryId
                        + "/"
                        + UUID.randomUUID()
                        + extension;

        // 트랜잭션 롤백 시 업로드 파일 정리
        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCompletion(int status) {

                                if (status != STATUS_ROLLED_BACK) {
                                    return;
                                }

                                try {

                                    storageService.delete(objectPath);

                                } catch (RuntimeException e) {

                                    log.error(
                                            "사진 파일 롤백 정리 실패. path={}",
                                            objectPath
                                    );
                                }
                            }
                        }
                );

        // Supabase Storage 업로드
        storageService.upload(
                objectPath,
                fileBytes,
                contentType
        );

        // 사진 정보 DB 저장
        MemoryPhoto photo = MemoryPhoto.builder()
                .memory(memory)
                .objectPath(objectPath)
                .contentType(contentType)
                .fileSize(fileBytes.length)
                .sortOrder(sortOrder)
                .build();

        MemoryPhoto savedPhoto =
                memoryPhotoRepository.saveAndFlush(photo);

        return toResponse(savedPhoto, null);
    }

    // 사진 목록 조회
    @Transactional(readOnly = true)
    public List<MemoryPhotoResponse> getPhotos(
            UUID memoryId,
            String firebaseUid
    ) {

        // 추억 소유권 확인
        memoryRepository
                .findByIdAndUserFirebaseUid(
                        memoryId,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        // 사진 목록 조회 및 임시 URL 생성
        return memoryPhotoRepository
                .findAllByMemoryIdOrderBySortOrderAsc(memoryId)
                .stream()
                .map(photo -> toResponse(
                        photo,
                        storageService.createSignedUrl(
                                photo.getObjectPath()
                        )
                ))
                .toList();
    }

    // 사진 삭제
    @Transactional
    public void deletePhoto(
            UUID memoryId,
            UUID photoId,
            String firebaseUid
    ) {

        // 사용자 잠금 및 탈퇴 여부 확인
        lockActiveUser(firebaseUid);

        // 추억 소유권 확인 및 잠금
        memoryRepository
                .findByIdAndUserFirebaseUidForUpdate(
                        memoryId,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "추억을 찾을 수 없습니다."
                        )
                );

        // 사진 조회 및 소유권 확인
        MemoryPhoto photo = memoryPhotoRepository
                .findByIdAndMemoryIdAndMemoryUserFirebaseUid(
                        photoId,
                        memoryId,
                        firebaseUid
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "사진을 찾을 수 없습니다."
                        )
                );

        String objectPath = photo.getObjectPath();

        // Storage 파일 삭제 작업 등록
        storageDeletionService.enqueue(objectPath);

        // DB 사진 정보 삭제
        memoryPhotoRepository.delete(photo);
        memoryPhotoRepository.flush();
    }

    // 사용자 잠금 및 탈퇴 여부 확인
    private void lockActiveUser(String firebaseUid) {

        var optionalUser = userRepository
                .findByFirebaseUidForUpdate(firebaseUid);

        if (accountDeletionJobRepository
                .existsByFirebaseUid(firebaseUid)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "회원 탈퇴가 진행 중이거나 완료된 계정입니다."
            );
        }

        optionalUser.orElseThrow(
                UserNotFoundException::new
        );
    }

    // 파일 크기 검증 및 읽기
    private byte[] readFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "사진 파일은 필수입니다."
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "사진 크기는 5MB 이하여야 합니다."
            );
        }

        try {

            return file.getBytes();

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "사진 파일을 읽을 수 없습니다."
            );
        }
    }

    // 파일 헤더를 이용한 이미지 형식 확인
    private String detectContentType(byte[] bytes) {

        // JPEG
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF) {

            return "image/jpeg";
        }

        // PNG
        if (bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 'P'
                && bytes[2] == 'N'
                && bytes[3] == 'G'
                && bytes[4] == 13
                && bytes[5] == 10
                && bytes[6] == 26
                && bytes[7] == 10) {

            return "image/png";
        }

        // WEBP
        if (bytes.length >= 12
                && bytes[0] == 'R'
                && bytes[1] == 'I'
                && bytes[2] == 'F'
                && bytes[3] == 'F'
                && bytes[8] == 'W'
                && bytes[9] == 'E'
                && bytes[10] == 'B'
                && bytes[11] == 'P') {

            return "image/webp";
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "JPG, PNG, WEBP 형식의 사진만 등록할 수 있습니다."
        );
    }

    // 비어 있는 사진 순서 확인
    private int findAvailableOrder(
            List<MemoryPhoto> photos
    ) {

        for (int order = 1;
             order <= MAX_PHOTO_COUNT;
             order++) {

            final int currentOrder = order;

            boolean occupied = photos.stream()
                    .anyMatch(photo ->
                            photo.getSortOrder() == currentOrder
                    );

            if (!occupied) {
                return order;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "사진을 추가할 수 없습니다."
        );
    }

    // Entity -> DTO 변환
    private MemoryPhotoResponse toResponse(
            MemoryPhoto photo,
            String signedUrl
    ) {

        return new MemoryPhotoResponse(
                photo.getId(),
                photo.getMemory().getId(),
                photo.getContentType(),
                photo.getFileSize(),
                photo.getSortOrder(),
                photo.getCreatedAt(),
                signedUrl
        );
    }
}
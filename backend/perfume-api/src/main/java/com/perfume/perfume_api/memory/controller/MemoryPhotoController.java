package com.perfume.perfume_api.memory.controller;

import com.perfume.perfume_api.memory.dto.MemoryPhotoResponse;
import com.perfume.perfume_api.memory.service.MemoryPhotoService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/memories/{memoryId}/photos")
@RequiredArgsConstructor
public class MemoryPhotoController {

    private final MemoryPhotoService memoryPhotoService;

    // 사진 업로드
    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryPhotoResponse uploadPhoto(
            @PathVariable UUID memoryId,
            @RequestPart("file") MultipartFile file,
            Authentication authentication
    ) {

        return memoryPhotoService.uploadPhoto(
                memoryId,
                file,
                authentication.getName()
        );
    }

    // 사진 목록 조회
    @GetMapping
    public ResponseEntity<List<MemoryPhotoResponse>> getPhotos(
            @PathVariable UUID memoryId,
            Authentication authentication
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(memoryPhotoService.getPhotos(
                        memoryId,
                        authentication.getName()
                ));
    }

    // 사진 삭제
    @DeleteMapping("/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhoto(
            @PathVariable UUID memoryId,
            @PathVariable UUID photoId,
            Authentication authentication
    ) {

        memoryPhotoService.deletePhoto(
                memoryId,
                photoId,
                authentication.getName()
        );
    }
}
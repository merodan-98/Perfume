package com.perfume.perfume_api.user.controller;

import com.perfume.perfume_api.user.dto.UserRequest;
import com.perfume.perfume_api.user.dto.UserResponse;
import com.perfume.perfume_api.user.dto.UserUpdateRequest;
import com.perfume.perfume_api.user.service.UserService;
import com.perfume.perfume_api.common.ApiResponse;
import com.perfume.perfume_api.security.RecentAuthenticationValidator;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final RecentAuthenticationValidator
            recentAuthenticationValidator;

    // 내 정보 조회
    @GetMapping("/me")
    public ApiResponse<UserResponse> getMe(
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return ApiResponse.success(
                "회원 조회 성공",
                userService.getMe(firebaseUid)
        );
    }

    // 신규 사용자 등록 또는 기존 사용자 반환
    @PostMapping
    public ApiResponse<UserResponse> createOrGetUser(
            @RequestBody @Valid UserRequest request,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return ApiResponse.success(
                "사용자 정보 연동 성공",
                userService.createOrGetUser(request, firebaseUid)
        );
    }

    // 내 정보 수정
    @PatchMapping("/me")
    public ApiResponse<UserResponse> updateMe(
            @RequestBody @Valid UserUpdateRequest request,
            Authentication authentication
    ) {

        String firebaseUid = authentication.getName();

        return ApiResponse.success(
                "회원정보 수정 성공",
                userService.updateMe(request, firebaseUid)
        );
    }

    // 회원 탈퇴
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(
            Authentication authentication
    ) {

        // 최근 5분 이내 인증 여부 확인
        recentAuthenticationValidator.validate(authentication);

        String firebaseUid = authentication.getName();

        boolean completed = userService.deleteMe(firebaseUid);

        // 회원 탈퇴 완료
        if (completed) {
            return ResponseEntity.noContent().build();
        }

        // 회원 탈퇴 작업 접수, 처리 미완료
        return ResponseEntity.accepted().build();
    }
}
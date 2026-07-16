package com.perfume.perfume_api.user.controller;

import com.perfume.perfume_api.user.dto.UserRequest;
import com.perfume.perfume_api.user.dto.UserResponse;
import com.perfume.perfume_api.user.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.perfume.perfume_api.common.ApiResponse;

import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
public ApiResponse<UserResponse> getUser(@PathVariable UUID id) {

    return ApiResponse.success(
            "회원 조회 성공",
            userService.getUser(id)
    );

}
@PostMapping
public ApiResponse<UserResponse> createUser(
        @RequestBody @Valid UserRequest request
) {

    return ApiResponse.success(
            "회원가입 성공",
            userService.createUser(request)
    );

}

}
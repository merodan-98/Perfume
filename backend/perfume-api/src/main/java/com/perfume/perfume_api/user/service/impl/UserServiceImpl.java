package com.perfume.perfume_api.user.service.impl;

import com.perfume.perfume_api.user.dto.UserRequest;
import com.perfume.perfume_api.user.dto.UserResponse;
import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;
import com.perfume.perfume_api.user.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.perfume.perfume_api.exception.UserNotFoundException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse getUser(UUID id) {

        User user = userRepository.findById(id)
        .orElseThrow(UserNotFoundException::new);

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .profileImage(user.getProfileImage())
                .createdAt(user.getCreatedAt())
                .build();
    }
    @Override
public UserResponse createUser(UserRequest request) {

    if (userRepository.existsByEmail(request.email())) {
        throw new RuntimeException("이미 가입된 이메일입니다.");
    }

    if (userRepository.existsByFirebaseUid(request.firebaseUid())) {
        throw new RuntimeException("이미 가입된 사용자입니다.");
    }

    User user = User.builder()
            .firebaseUid(request.firebaseUid())
            .email(request.email())
            .nickname(request.nickname())
            .build();

    User saved = userRepository.save(user);

    return UserResponse.builder()
            .id(saved.getId())
            .email(saved.getEmail())
            .nickname(saved.getNickname())
            .profileImage(saved.getProfileImage())
            .createdAt(saved.getCreatedAt())
            .build();
}
}

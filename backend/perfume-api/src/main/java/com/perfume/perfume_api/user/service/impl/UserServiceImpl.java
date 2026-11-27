package com.perfume.perfume_api.user.service.impl;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;

import com.perfume.perfume_api.user.dto.UserRequest;
import com.perfume.perfume_api.user.dto.UserResponse;
import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;
import com.perfume.perfume_api.user.service.UserService;
import com.perfume.perfume_api.exception.UserNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    // 내 정보 조회
    @Override
    @Transactional(readOnly = true)
    public UserResponse getMe(String firebaseUid) {

        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        return toResponse(user);
    }

    // 신규 사용자 등록 또는 기존 사용자 반환
    @Override
    @Transactional
    public UserResponse createOrGetUser(
            UserRequest request,
            String firebaseUid
    ) {

        // 1. 기존 사용자 확인
        Optional<User> existingUser =
                userRepository.findByFirebaseUid(firebaseUid);

        if (existingUser.isPresent()) {
            return toResponse(existingUser.get());
        }

        // 2. Firebase 사용자 정보 조회
        UserRecord firebaseUser;

        try {
            firebaseUser = FirebaseAuth.getInstance()
                    .getUser(firebaseUid);

        } catch (FirebaseAuthException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Firebase 사용자 정보를 조회할 수 없습니다.",
                    e
            );
        }

        // 3. Firebase 이메일 확인
        String email = firebaseUser.getEmail();

        if (email == null || email.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Firebase 계정에 이메일 정보가 없습니다."
            );
        }

        // 4. 이메일 중복 확인
        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 가입된 이메일입니다."
            );
        }

        // 5. 신규 사용자 생성
        User user = User.builder()
                .firebaseUid(firebaseUid)
                .email(email)
                .nickname(request.nickname())
                .build();

        // 6. Supabase 저장
        User saved = userRepository.save(user);

        return toResponse(saved);
    }

    // Entity -> DTO 변환
    private UserResponse toResponse(User user) {

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .profileImage(user.getProfileImage())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
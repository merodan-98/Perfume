package com.perfume.perfume_api.user.service.impl;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;

import com.perfume.perfume_api.user.dto.UserRequest;
import com.perfume.perfume_api.user.dto.UserResponse;
import com.perfume.perfume_api.user.dto.UserUpdateRequest;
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

        Optional<User> existingUser =
                userRepository.findByFirebaseUid(firebaseUid);

        if (existingUser.isPresent()) {
            return toResponse(existingUser.get());
        }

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

        String email = firebaseUser.getEmail();

        if (email == null || email.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Firebase 계정에 이메일 정보가 없습니다."
            );
        }

        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 가입된 이메일입니다."
            );
        }

        User user = User.builder()
                .firebaseUid(firebaseUid)
                .email(email)
                .nickname(request.nickname())
                .build();

        User saved = userRepository.save(user);

        return toResponse(saved);
    }

    // 내 정보 수정
    @Override
    @Transactional
    public UserResponse updateMe(
            UserUpdateRequest request,
            String firebaseUid
    ) {

        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        user.setNickname(request.nickname().strip());

        return toResponse(user);
    }

    // 회원 탈퇴
    @Override
    @Transactional
    public void deleteMe(String firebaseUid) {

        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(UserNotFoundException::new);

        // Supabase 사용자 삭제
        // ON DELETE CASCADE에 의해 추억도 자동 삭제
        userRepository.delete(user);

        // Firebase 계정 삭제 전 DB 삭제 쿼리 실행
        userRepository.flush();

        try {

            // Firebase Authentication 계정 삭제
            FirebaseAuth.getInstance().deleteUser(firebaseUid);

        } catch (FirebaseAuthException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Firebase 계정 삭제에 실패했습니다.",
                    e
            );
        }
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
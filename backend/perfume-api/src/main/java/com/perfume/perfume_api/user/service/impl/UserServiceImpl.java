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

import com.perfume.perfume_api.user.deletion.entity.AccountDeletionJob;
import com.perfume.perfume_api.user.deletion.enums.AccountDeletionStatus;
import com.perfume.perfume_api.user.deletion.service.AccountDeletionTransactionService;
import com.perfume.perfume_api.user.deletion.service.AccountDeletionProcessor;

import com.perfume.perfume_api.exception.UserNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final AccountDeletionTransactionService
            accountDeletionTransactionService;

    private final AccountDeletionProcessor
            accountDeletionProcessor;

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
    public boolean deleteMe(String firebaseUid) {

        // 회원 탈퇴 작업 등록 및 DB 커밋
        UUID jobId = accountDeletionTransactionService
                .createJob(firebaseUid);

        // 회원 탈퇴 작업 실행
        boolean completed =
                accountDeletionProcessor.process(jobId);

        if (completed) {
            return true;
        }

        // 실제 DB에 저장된 작업 상태 확인
        AccountDeletionJob job;

        try {

            job = accountDeletionTransactionService
                    .getJob(jobId);

        } catch (RuntimeException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "회원 탈퇴 작업 상태를 확인할 수 없습니다.",
                    e
            );
        }

        // 다른 요청 또는 Scheduler에서 이미 완료한 경우
        if (job.getStatus() ==
                AccountDeletionStatus.COMPLETED) {

            return true;
        }

        // 최대 재시도 횟수 소진 또는 재시도 불가능
        if (job.getNextRetryAt() == null) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "회원 탈퇴를 완료하지 못했습니다. " +
                    "관리자에게 문의해 주세요."
            );
        }

        // 재시도 예정 상태
        return false;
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
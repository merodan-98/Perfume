package com.perfume.perfume_api.user.deletion.service;

import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;

import com.perfume.perfume_api.user.deletion.entity.AccountDeletionJob;
import com.perfume.perfume_api.user.deletion.enums.AccountDeletionStatus;
import com.perfume.perfume_api.user.deletion.repository.AccountDeletionJobRepository;

import com.perfume.perfume_api.user.entity.User;
import com.perfume.perfume_api.user.repository.UserRepository;
import com.perfume.perfume_api.exception.UserNotFoundException;

import com.perfume.perfume_api.memory.repository.MemoryPhotoRepository;
import com.perfume.perfume_api.storage.SupabaseStorageService;
import com.perfume.perfume_api.storage.service.StorageDeletionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountDeletionTransactionService {

    private static final int MAX_RETRY_COUNT = 5;

    private static final Duration RETRY_DELAY =
            Duration.ofMinutes(5);

    private final AccountDeletionJobRepository
            accountDeletionJobRepository;

    private final UserRepository userRepository;

    private final MemoryPhotoRepository memoryPhotoRepository;

    private final SupabaseStorageService storageService;

    private final StorageDeletionService storageDeletionService;

    // 회원 탈퇴 작업 등록
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public UUID createJob(String firebaseUid) {

        Optional<AccountDeletionJob> existingJob =
                accountDeletionJobRepository
                        .findByFirebaseUid(firebaseUid);

        if (existingJob.isPresent()) {
            return existingJob.get().getId();
        }

        Optional<User> optionalUser =
                userRepository
                        .findByFirebaseUidForUpdate(firebaseUid);

        // 사용자 잠금 대기 중 생성된 작업 재확인
        existingJob = accountDeletionJobRepository
                .findByFirebaseUid(firebaseUid);

        if (existingJob.isPresent()) {
            return existingJob.get().getId();
        }

        User user = optionalUser
                .orElseThrow(UserNotFoundException::new);

        AccountDeletionJob job =
                AccountDeletionJob.builder()
                        .firebaseUid(firebaseUid)
                        .userId(user.getId())
                        .status(AccountDeletionStatus.PENDING)
                        .firebaseDeleted(false)
                        .retryCount(0)
                        .nextRetryAt(Instant.now())
                        .build();

        return accountDeletionJobRepository
                .saveAndFlush(job)
                .getId();
    }

    // 실제 회원 탈퇴 작업 처리
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            rollbackFor = Exception.class
    )
    public boolean executeJob(UUID jobId)
            throws FirebaseAuthException {

        AccountDeletionJob job = findJobForUpdate(jobId);

        // 이미 완료된 작업
        if (job.getStatus() ==
                AccountDeletionStatus.COMPLETED) {

            return true;
        }

        // 실행 가능한 작업인지 확인
        if (!isExecutable(job)) {
            return false;
        }

        // Firebase 계정 삭제
        if (!job.isFirebaseDeleted()) {

            try {

                FirebaseAuth.getInstance()
                        .deleteUser(job.getFirebaseUid());

            } catch (FirebaseAuthException e) {

                // 이미 삭제된 계정은 성공으로 처리
                if (e.getAuthErrorCode() !=
                        AuthErrorCode.USER_NOT_FOUND) {

                    recordFailure(
                            job,
                            "Firebase 계정 삭제 오류: "
                                    + e.getAuthErrorCode()
                    );

                    return false;
                }
            }

            job.setFirebaseDeleted(true);
        }

        // 탈퇴 대상 회원 조회 및 잠금
        Optional<User> optionalUser =
                userRepository.findByFirebaseUidForUpdate(
                        job.getFirebaseUid()
                );

        // 탈퇴 회원의 ID 일치 여부 확인
        if (optionalUser.isPresent()
                && !optionalUser.get().getId()
                        .equals(job.getUserId())) {

            throw new IllegalStateException(
                    "탈퇴 대상 회원 정보가 일치하지 않습니다."
            );
        }

        // 이전에 등록된 미처리 Storage 삭제 작업 전체 처리
        storageDeletionService.deletePendingFilesByUser(
                job.getUserId()
        );

        // 아직 발견되지 않은 고아 사진 전체 삭제
        storageDeletionService.deleteOrphanFilesByUser(
                job.getUserId()
        );

        if (optionalUser.isPresent()) {

            User user = optionalUser.get();

            // 탈퇴 회원의 전체 사진 저장 경로 조회
            List<String> objectPaths =
                    memoryPhotoRepository
                            .findObjectPathsByUserId(
                                    user.getId()
                            );

            // Supabase Storage 실제 사진 파일 삭제
            for (String objectPath : objectPaths) {

                storageService.delete(objectPath);
            }

            // Supabase 회원 삭제
            // 추억 및 사진 정보는 ON DELETE CASCADE로 삭제
            userRepository.delete(user);
            userRepository.flush();
        }

        // 작업 완료
        job.setStatus(AccountDeletionStatus.COMPLETED);
        job.setCompletedAt(Instant.now());
        job.setNextRetryAt(null);
        job.setLastError(null);

        return true;
    }

    // DB 처리 실패 등 롤백 이후 실패 기록
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void failJob(UUID jobId, String errorMessage) {

        AccountDeletionJob job = findJobForUpdate(jobId);

        // 다른 요청에서 이미 완료한 경우 변경하지 않음
        if (!isExecutable(job)) {
            return;
        }

        recordFailure(job, errorMessage);
    }

    // 현재 탈퇴 작업 상태 조회
    @Transactional(readOnly = true)
    public AccountDeletionJob getJob(UUID jobId) {

        return accountDeletionJobRepository
                .findById(jobId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "회원 탈퇴 작업을 찾을 수 없습니다."
                        )
                );
    }

    // 실패 상태 및 다음 재시도 시간 기록
    private void recordFailure(
            AccountDeletionJob job,
            String errorMessage
    ) {

        int failureCount = job.getRetryCount() + 1;

        job.setRetryCount(failureCount);
        job.setStatus(AccountDeletionStatus.FAILED);
        job.setLastError(errorMessage);

        if (failureCount <= MAX_RETRY_COUNT) {

            job.setNextRetryAt(
                    Instant.now().plus(RETRY_DELAY)
            );

            log.warn(
                    "회원 탈퇴 실패 및 재시도 예약. "
                            + "jobId={}, failureCount={}, nextRetryAt={}",
                    job.getId(),
                    failureCount,
                    job.getNextRetryAt()
            );

        } else {

            job.setNextRetryAt(null);

            log.error(
                    "회원 탈퇴 최대 재시도 횟수 소진. "
                            + "jobId={}, failureCount={}",
                    job.getId(),
                    failureCount
            );
        }
    }

    // 실행 가능한 작업인지 확인
    private boolean isExecutable(AccountDeletionJob job) {

        if (job.getStatus() != AccountDeletionStatus.PENDING &&
                job.getStatus() != AccountDeletionStatus.FAILED) {

            return false;
        }

        if (job.getRetryCount() > MAX_RETRY_COUNT) {
            return false;
        }

        return job.getNextRetryAt() != null &&
                !job.getNextRetryAt().isAfter(Instant.now());
    }

    // 탈퇴 작업 조회 및 잠금
    private AccountDeletionJob findJobForUpdate(UUID jobId) {

        return accountDeletionJobRepository
                .findByIdForUpdate(jobId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "회원 탈퇴 작업을 찾을 수 없습니다."
                        )
                );
    }
}
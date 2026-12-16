package com.perfume.perfume_api.storage.service;

import com.perfume.perfume_api.storage.SupabaseStorageService;
import com.perfume.perfume_api.storage.entity.StorageDeletionJob;
import com.perfume.perfume_api.storage.repository.StorageDeletionJobRepository;
import com.perfume.perfume_api.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class StorageDeletionService {

    private static final Duration RETRY_DELAY =
            Duration.ofMinutes(5);

    private static final Duration ORPHAN_MIN_AGE =
            Duration.ofHours(1);

    private static final String UUID_PATTERN =
            "[0-9a-f]{8}-[0-9a-f]{4}-"
                    + "[0-9a-f]{4}-[0-9a-f]{4}-"
                    + "[0-9a-f]{12}";

    // Perfume에서 생성하는 사진 경로 형식
    private static final String OBJECT_PATH_REGEX =
            "^" + UUID_PATTERN
                    + "/" + UUID_PATTERN
                    + "/" + UUID_PATTERN
                    + "[.](jpg|png|webp)$";

    private static final Pattern OBJECT_PATH_PATTERN =
            Pattern.compile(OBJECT_PATH_REGEX);

    private final StorageDeletionJobRepository
            storageDeletionJobRepository;

    private final SupabaseStorageService storageService;

    private final UserRepository userRepository;

    @Value("${supabase.storage.bucket}")
    private String bucket;

    // Storage 파일 삭제 작업 등록
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(String objectPath) {

        // 동일한 삭제 작업 중복 등록 방지
        if (storageDeletionJobRepository
                .existsByObjectPath(objectPath)) {

            return;
        }

        StorageDeletionJob job =
                StorageDeletionJob.builder()
                        .objectPath(objectPath)
                        .retryCount(0)
                        .nextRetryAt(Instant.now())
                        .build();

        storageDeletionJobRepository.save(job);
    }

    // 실제 Storage 파일 삭제 작업 실행
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void executeJob(UUID jobId) {

        Optional<StorageDeletionJob> optionalJob =
                storageDeletionJobRepository
                        .findByIdForUpdate(jobId);

        // 이미 처리된 작업
        if (optionalJob.isEmpty()) {
            return;
        }

        StorageDeletionJob job = optionalJob.get();

        // 재시도 시간이 아직 도래하지 않은 경우
        if (job.getNextRetryAt().isAfter(Instant.now())) {
            return;
        }

        try {

            storageService.delete(
                    job.getObjectPath()
            );

        } catch (ResponseStatusException e) {

            recordFailure(job, e);

            return;
        }

        // 삭제 성공 시 작업 데이터 제거
        storageDeletionJobRepository.delete(job);
        storageDeletionJobRepository.flush();

        log.info(
                "Storage 파일 삭제 완료. jobId={}, path={}",
                jobId,
                job.getObjectPath()
        );
    }

    // 회원 탈퇴 시 미처리 Storage 파일 전체 삭제
    @Transactional(propagation = Propagation.MANDATORY)
    public void deletePendingFilesByUser(UUID userId) {

        String pathPattern = userId + "/%";

        List<StorageDeletionJob> jobs =
                storageDeletionJobRepository
                        .findAllByUserPathForUpdate(
                                pathPattern
                        );

        if (jobs.isEmpty()) {
            return;
        }

        log.info(
                "회원 탈퇴 미처리 Storage 삭제 작업 처리 시작. "
                        + "userId={}, count={}",
                userId,
                jobs.size()
        );

        for (StorageDeletionJob job : jobs) {

            storageService.delete(
                    job.getObjectPath()
            );

            storageDeletionJobRepository.delete(job);
        }

        storageDeletionJobRepository.flush();

        log.info(
                "회원 탈퇴 미처리 Storage 삭제 작업 처리 완료. "
                        + "userId={}, count={}",
                userId,
                jobs.size()
        );
    }

    // 회원 탈퇴 시 미발견 고아 파일 전체 삭제
    // 호출하는 회원 탈퇴 트랜잭션에서 사용자 잠금 필요
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteOrphanFilesByUser(UUID userId) {

        List<String> objectPaths =
                storageDeletionJobRepository
                        .findOrphanObjectPathsByUser(
                                bucket,
                                userId + "/%",
                                OBJECT_PATH_REGEX
                        );

        if (objectPaths.isEmpty()) {
            return;
        }

        log.info(
                "회원 탈퇴 고아 파일 삭제 시작. "
                        + "userId={}, count={}",
                userId,
                objectPaths.size()
        );

        for (String objectPath : objectPaths) {

            storageService.delete(objectPath);
        }

        log.info(
                "회원 탈퇴 고아 파일 삭제 완료. "
                        + "userId={}, count={}",
                userId,
                objectPaths.size()
        );
    }

    // 고아 파일 후보 조회
    @Transactional(readOnly = true)
    public List<String> findOrphanObjectPaths() {

        Instant cutoff = Instant.now()
                .minus(ORPHAN_MIN_AGE);

        return storageDeletionJobRepository
                .findOrphanObjectPaths(
                        bucket,
                        cutoff,
                        OBJECT_PATH_REGEX
                );
    }

    // 고아 파일 재확인 및 삭제 작업 등록
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            isolation = Isolation.READ_COMMITTED
    )
    public void enqueueOrphan(String objectPath) {

        // Perfume에서 생성한 사진 경로만 처리
        if (objectPath == null
                || !OBJECT_PATH_PATTERN
                        .matcher(objectPath)
                        .matches()) {

            log.warn(
                    "고아 파일 검사 제외. 잘못된 저장 경로"
            );

            return;
        }

        // 저장 경로에서 회원 UUID 추출
        UUID userId = UUID.fromString(
                objectPath.substring(
                        0,
                        objectPath.indexOf('/')
                )
        );

        // 사용자 잠금 획득
        // 회원이 이미 탈퇴한 경우에도 정리는 진행
        userRepository.findByIdForUpdate(userId);

        Instant cutoff = Instant.now()
                .minus(ORPHAN_MIN_AGE);

        // 잠금 획득 후 고아 파일 여부 재확인
        int inserted =
                storageDeletionJobRepository
                        .enqueueOrphanIfEligible(
                                bucket,
                                objectPath,
                                cutoff
                        );

        if (inserted > 0) {

            log.info(
                    "고아 파일 삭제 작업 등록. path={}",
                    objectPath
            );
        }
    }

    // 삭제 실패 및 재시도 시간 기록
    private void recordFailure(
            StorageDeletionJob job,
            ResponseStatusException e
    ) {

        int retryCount = job.getRetryCount();

        if (retryCount < Integer.MAX_VALUE) {
            retryCount++;
        }

        job.setRetryCount(retryCount);

        job.setNextRetryAt(
                Instant.now().plus(RETRY_DELAY)
        );

        job.setLastError(
                "Storage 삭제 실패: " + e.getStatusCode()
        );

        log.warn(
                "Storage 파일 삭제 실패 및 재시도 예약. "
                        + "jobId={}, retryCount={}, nextRetryAt={}",
                job.getId(),
                job.getRetryCount(),
                job.getNextRetryAt()
        );
    }
}
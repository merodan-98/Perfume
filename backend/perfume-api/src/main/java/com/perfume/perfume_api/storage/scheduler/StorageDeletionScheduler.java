package com.perfume.perfume_api.storage.scheduler;

import com.perfume.perfume_api.storage.repository.StorageDeletionJobRepository;
import com.perfume.perfume_api.storage.service.StorageDeletionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageDeletionScheduler {

    private static final int BATCH_SIZE = 100;

    private final StorageDeletionJobRepository
            storageDeletionJobRepository;

    private final StorageDeletionService
            storageDeletionService;

    // 미처리 Storage 삭제 작업 실행
    @Scheduled(
            fixedDelay = 60000,
            initialDelay = 10000
    )
    public void processDeletionJobs() {

        List<UUID> jobIds =
                storageDeletionJobRepository
                        .findReadyJobIds(
                                Instant.now(),
                                PageRequest.of(0, BATCH_SIZE)
                        );

        if (jobIds.isEmpty()) {
            return;
        }

        log.info(
                "Storage 삭제 작업 처리 시작. count={}",
                jobIds.size()
        );

        for (UUID jobId : jobIds) {

            try {

                storageDeletionService.executeJob(jobId);

            } catch (Exception e) {

                log.error(
                        "Storage 삭제 작업 처리 오류. "
                                + "jobId={}, errorType={}",
                        jobId,
                        e.getClass().getSimpleName()
                );
            }
        }
    }

    // Storage 고아 파일 검사 및 복구 작업 등록
    @Scheduled(
            fixedDelay = 3600000,
            initialDelay = 30000
    )
    public void recoverOrphanFiles() {

        log.info("Storage 고아 파일 검사 시작");

        List<String> objectPaths =
                storageDeletionService
                        .findOrphanObjectPaths();

        if (objectPaths.isEmpty()) {

            log.info(
                    "Storage 고아 파일 검사 완료. 대상 없음"
            );

            return;
        }

        log.info(
                "Storage 고아 파일 후보 발견. count={}",
                objectPaths.size()
        );

        for (String objectPath : objectPaths) {

            try {

                storageDeletionService
                        .enqueueOrphan(objectPath);

            } catch (Exception e) {

                log.error(
                        "고아 파일 복구 작업 등록 실패. "
                                + "path={}, errorType={}",
                        objectPath,
                        e.getClass().getSimpleName()
                );
            }
        }

        log.info("Storage 고아 파일 검사 완료");
    }
}
package com.perfume.perfume_api.user.deletion.scheduler;

import com.perfume.perfume_api.user.deletion.entity.AccountDeletionJob;
import com.perfume.perfume_api.user.deletion.enums.AccountDeletionStatus;
import com.perfume.perfume_api.user.deletion.repository.AccountDeletionJobRepository;
import com.perfume.perfume_api.user.deletion.service.AccountDeletionProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountDeletionScheduler {

    private final AccountDeletionJobRepository
            accountDeletionJobRepository;

    private final AccountDeletionProcessor
            accountDeletionProcessor;

    // 서버 시작 10초 후 실행
    // 이전 실행 종료 후 60초마다 반복
    @Scheduled(
            initialDelay = 10_000,
            fixedDelay = 60_000
    )
    public void retryDeletionJobs() {

        Instant now = Instant.now();

        try {

            // 서버 종료 등으로 실행되지 않은 작업
            processJobs(
                    AccountDeletionStatus.PENDING,
                    now
            );

            // 이전 실행에서 실패한 작업
            processJobs(
                    AccountDeletionStatus.FAILED,
                    now
            );

        } catch (Exception e) {

            log.error(
                    "회원 탈퇴 재시도 작업 조회 실패",
                    e
            );
        }
    }

    private void processJobs(
            AccountDeletionStatus status,
            Instant now
    ) {

        List<AccountDeletionJob> jobs =
                accountDeletionJobRepository
                        .findTop100ByStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
                                status,
                                now
                        );

        if (jobs.isEmpty()) {
            return;
        }

        log.info(
                "회원 탈퇴 재처리 대상: status={}, count={}",
                status,
                jobs.size()
        );

        for (AccountDeletionJob job : jobs) {

            accountDeletionProcessor.process(
                    job.getId()
            );
        }
    }
}
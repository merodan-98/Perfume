package com.perfume.perfume_api.user.deletion.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountDeletionProcessor {

    private final AccountDeletionTransactionService
            transactionService;

    // 회원 탈퇴 작업 실행
    public boolean process(UUID jobId) {

        try {

            boolean completed =
                    transactionService.executeJob(jobId);

            if (completed) {

                log.info(
                        "회원 탈퇴 작업 완료. jobId={}",
                        jobId
                );
            }

            return completed;

        } catch (Exception e) {

            log.error(
                    "회원 탈퇴 작업 실패. jobId={}, errorType={}",
                    jobId,
                    e.getClass().getSimpleName()
            );

            try {

                transactionService.failJob(
                        jobId,
                        "회원 탈퇴 처리 오류: "
                                + e.getClass().getSimpleName()
                );

            } catch (Exception recordException) {

                log.error(
                        "회원 탈퇴 실패 상태 기록 불가. jobId={}, errorType={}",
                        jobId,
                        recordException.getClass().getSimpleName()
                );
            }

            return false;
        }
    }
}
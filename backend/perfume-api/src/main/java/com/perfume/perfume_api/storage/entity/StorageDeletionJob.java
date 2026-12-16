package com.perfume.perfume_api.storage.entity;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "storage_deletion_jobs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StorageDeletionJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // 삭제할 Storage 파일 경로
    @Column(
            name = "object_path",
            nullable = false,
            unique = true,
            columnDefinition = "TEXT"
    )
    private String objectPath;

    // 삭제 실패 횟수
    @Column(
            name = "retry_count",
            nullable = false
    )
    private int retryCount;

    // 다음 재시도 시간
    @Column(
            name = "next_retry_at",
            nullable = false
    )
    private Instant nextRetryAt;

    // 마지막 오류 내용
    @Column(
            name = "last_error",
            columnDefinition = "TEXT"
    )
    private String lastError;

    // 작업 생성 시간
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (nextRetryAt == null) {
            nextRetryAt = now;
        }
    }
}
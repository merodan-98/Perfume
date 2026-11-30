package com.perfume.perfume_api.user.deletion.entity;

import com.perfume.perfume_api.user.deletion.enums.AccountDeletionStatus;

import jakarta.persistence.*;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "account_deletion_jobs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountDeletionJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(
            name = "firebase_uid",
            nullable = false,
            unique = true,
            length = 128
    )
    private String firebaseUid;

    @Column(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    @Builder.Default
    private AccountDeletionStatus status =
            AccountDeletionStatus.PENDING;

    @Column(
            name = "firebase_deleted",
            nullable = false
    )
    @Builder.Default
    private boolean firebaseDeleted = false;

    @Column(
            name = "retry_count",
            nullable = false
    )
    @Builder.Default
    private int retryCount = 0;

    @Column(
            name = "last_error",
            columnDefinition = "TEXT"
    )
    private String lastError;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(
            name = "updated_at",
            nullable = false
    )
    private Instant updatedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = Instant.now();
    }
}
-- ==================================================
-- Perfume
-- Migration: 001_account_deletion
-- Date: 2026-11-30
-- Description: 회원 탈퇴 및 실패 복구 기능
-- ==================================================

BEGIN;

-- 1. 회원 삭제 시 관련 추억 자동 삭제

ALTER TABLE public.memories
DROP CONSTRAINT IF EXISTS fkia77spbkhm2x332hxi2bfj1md;

ALTER TABLE public.memories
DROP CONSTRAINT IF EXISTS fk_memories_user;

ALTER TABLE public.memories
ADD CONSTRAINT fk_memories_user
FOREIGN KEY (user_id)
REFERENCES public.users(id)
ON DELETE CASCADE;


-- 2. 회원 탈퇴 작업 테이블 생성

CREATE TABLE public.account_deletion_jobs (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    firebase_uid VARCHAR(128) NOT NULL UNIQUE,

    user_id UUID NOT NULL UNIQUE,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    firebase_deleted BOOLEAN NOT NULL DEFAULT FALSE,

    retry_count INTEGER NOT NULL DEFAULT 0,

    last_error TEXT,

    next_retry_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    completed_at TIMESTAMPTZ,

    CONSTRAINT chk_account_deletion_status
        CHECK (
            status IN (
                'PENDING',
                'FAILED',
                'COMPLETED'
            )
        ),

    CONSTRAINT chk_account_deletion_retry_count
        CHECK (retry_count >= 0)
);


-- 3. 자동 재시도 조회용 인덱스

CREATE INDEX idx_account_deletion_jobs_retry
ON public.account_deletion_jobs (
    status,
    next_retry_at
);


-- 4. RLS 활성화

ALTER TABLE public.account_deletion_jobs
ENABLE ROW LEVEL SECURITY;


-- 5. 클라이언트 직접 접근 제한

REVOKE ALL
ON TABLE public.account_deletion_jobs
FROM anon, authenticated;


COMMIT;
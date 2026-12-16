BEGIN;

CREATE TABLE public.storage_deletion_jobs (

    id UUID PRIMARY KEY
        DEFAULT gen_random_uuid(),

    object_path TEXT NOT NULL UNIQUE,

    retry_count INTEGER NOT NULL
        DEFAULT 0,

    next_retry_at TIMESTAMPTZ NOT NULL
        DEFAULT NOW(),

    last_error TEXT,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT NOW(),

    CONSTRAINT chk_storage_deletion_retry_count
        CHECK (retry_count >= 0)
);

-- 재시도 대상 작업 조회용 인덱스
CREATE INDEX idx_storage_deletion_jobs_next_retry_at
    ON public.storage_deletion_jobs (next_retry_at);

-- 클라이언트 직접 접근 차단
ALTER TABLE public.storage_deletion_jobs
    ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.storage_deletion_jobs
    FROM anon, authenticated;

COMMIT;
-- ==================================================
-- Perfume
-- Migration: 003_memory_photos
-- Date: 2026-11-30
-- Description: 추억 사진 관리 테이블 생성
-- Storage bucket: memory-photos (Private)
-- ==================================================

BEGIN;

CREATE TABLE public.memory_photos (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    memory_id UUID NOT NULL,

    object_path TEXT NOT NULL UNIQUE,

    content_type VARCHAR(50) NOT NULL,

    file_size BIGINT NOT NULL,

    sort_order INTEGER NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_memory_photos_memory
        FOREIGN KEY (memory_id)
        REFERENCES public.memories(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_memory_photos_content_type
        CHECK (
            content_type IN (
                'image/jpeg',
                'image/png',
                'image/webp'
            )
        ),

    CONSTRAINT chk_memory_photos_file_size
        CHECK (
            file_size > 0
            AND file_size <= 5242880
        ),

    CONSTRAINT chk_memory_photos_sort_order
        CHECK (sort_order BETWEEN 1 AND 3),

    CONSTRAINT uq_memory_photos_order
        UNIQUE (memory_id, sort_order)
);

-- RLS 활성화
ALTER TABLE public.memory_photos
ENABLE ROW LEVEL SECURITY;

-- 클라이언트 직접 접근 제한
REVOKE ALL
ON TABLE public.memory_photos
FROM anon, authenticated;

COMMIT;
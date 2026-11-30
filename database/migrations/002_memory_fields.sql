-- ==================================================
-- Perfume
-- Migration: 002_memory_fields
-- Date: 2026-11-30
-- Description: 추억 날짜 및 즐겨찾기 필드 추가
-- ==================================================

BEGIN;

-- 1. 실제 추억 날짜 추가
ALTER TABLE public.memories
ADD COLUMN visited_at TIMESTAMPTZ;

-- 2. 기존 추억 날짜 보정 (한국 시간 기준)
UPDATE public.memories
SET visited_at = created_at AT TIME ZONE 'Asia/Seoul'
WHERE visited_at IS NULL;

-- 3. 추억 날짜 필수 설정
ALTER TABLE public.memories
ALTER COLUMN visited_at SET NOT NULL;

-- 4. 즐겨찾기 추가
ALTER TABLE public.memories
ADD COLUMN is_favorite BOOLEAN NOT NULL DEFAULT FALSE;

-- 5. 기존 DB와 Entity 제약조건 일치
ALTER TABLE public.memories
ALTER COLUMN song_id SET NOT NULL,
ALTER COLUMN memo SET NOT NULL,
ALTER COLUMN place_name SET NOT NULL,
ALTER COLUMN latitude SET NOT NULL,
ALTER COLUMN longitude SET NOT NULL,
ALTER COLUMN address TYPE TEXT;

COMMIT;
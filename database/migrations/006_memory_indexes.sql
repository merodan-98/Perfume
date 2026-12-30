-- ==================================================
-- Perfume
-- Migration: 006_memory_indexes
-- Description: 추억 조회 및 정렬 성능 개선
-- ==================================================

BEGIN;

-- 사용자별 방문일 조회 및 정렬
CREATE INDEX IF NOT EXISTS idx_memories_user_visited_at
ON public.memories (
    user_id,
    visited_at DESC,
    id DESC
);

-- 사용자별 작성일 조회 및 정렬
CREATE INDEX IF NOT EXISTS idx_memories_user_created_at
ON public.memories (
    user_id,
    created_at DESC,
    id DESC
);

COMMIT;
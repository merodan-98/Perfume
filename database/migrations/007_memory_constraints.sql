-- ==================================================
-- Perfume
-- Migration: 007_memory_constraints
-- Description: 추억 위치 데이터 무결성 강화
-- ==================================================

BEGIN;

-- 위도 범위 검증
ALTER TABLE public.memories
ADD CONSTRAINT chk_memories_latitude
CHECK (
    latitude >= -90
    AND latitude <= 90
);

-- 경도 범위 검증
ALTER TABLE public.memories
ADD CONSTRAINT chk_memories_longitude
CHECK (
    longitude >= -180
    AND longitude <= 180
);

COMMIT;
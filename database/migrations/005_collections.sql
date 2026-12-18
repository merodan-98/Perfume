BEGIN;

-- ==================================================
-- 1. 컬렉션 테이블 생성
-- ==================================================

CREATE TABLE public.collections (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    title VARCHAR(100) NOT NULL,

    description TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_collections_user
        FOREIGN KEY (user_id)
        REFERENCES public.users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_collections_title
        CHECK (CHAR_LENGTH(TRIM(title)) BETWEEN 1 AND 100),

    CONSTRAINT chk_collections_description
        CHECK (CHAR_LENGTH(description) <= 1000)

);

-- ==================================================
-- 2. 컬렉션과 추억 연결 테이블 생성
-- ==================================================

CREATE TABLE public.collection_memories (

    collection_id UUID NOT NULL,

    memory_id UUID NOT NULL,

    CONSTRAINT pk_collection_memories
        PRIMARY KEY (collection_id, memory_id),

    CONSTRAINT fk_collection_memories_collection
        FOREIGN KEY (collection_id)
        REFERENCES public.collections(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_collection_memories_memory
        FOREIGN KEY (memory_id)
        REFERENCES public.memories(id)
        ON DELETE CASCADE

);

-- ==================================================
-- 3. 인덱스 생성
-- ==================================================

CREATE INDEX idx_collections_user_id
    ON public.collections(user_id);

CREATE INDEX idx_collection_memories_memory_id
    ON public.collection_memories(memory_id);

-- ==================================================
-- 4. RLS 활성화
-- ==================================================

ALTER TABLE public.collections
    ENABLE ROW LEVEL SECURITY;

ALTER TABLE public.collection_memories
    ENABLE ROW LEVEL SECURITY;

-- ==================================================
-- 5. 클라이언트 직접 접근 차단
-- ==================================================

REVOKE ALL ON TABLE public.collections
    FROM anon, authenticated;

REVOKE ALL ON TABLE public.collection_memories
    FROM anon, authenticated;

COMMIT;
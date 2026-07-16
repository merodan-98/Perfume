# DB 설계서 v4

## 프로젝트명

Perfume

> 음악과 장소, 사진을 함께 기록하는 추억 아카이브 서비스

---

# 데이터베이스

PostgreSQL (Supabase)

---

# ERD 개요

User
 ├───────────────┐
 │               │
 ▼               ▼
Trip          Memory
                 │
        ┌────────┴─────────┐
        ▼                  ▼
      Song              Photo
        │
        ▼
    MemoryTag
        ▲
        │
       Tag

---

# 1. users

|컬럼|타입|옵션|
|----|----|----|
|id|UUID|PK|
|firebase_uid|VARCHAR(255)|NOT NULL UNIQUE|
|email|VARCHAR(255)|NOT NULL UNIQUE|
|nickname|VARCHAR(50)|NOT NULL|
|profile_image|TEXT|NULL|
|created_at|TIMESTAMP|NOT NULL|
|updated_at|TIMESTAMP|NOT NULL|

설명

- Firebase 사용자 ID
- 이메일 중복 불가
- 닉네임은 변경 가능
- 프로필 이미지는 Supabase Storage URL

---

# 2. songs

|컬럼|타입|옵션|
|----|----|----|
|id|UUID|PK|
|spotify_id|VARCHAR(100)|UNIQUE|
|title|VARCHAR(255)|NOT NULL|
|artist|VARCHAR(255)|NOT NULL|
|album|VARCHAR(255)|NULL|
|album_image|TEXT|NULL|
|preview_url|TEXT|NULL|
|external_url|TEXT|NULL|
|created_at|TIMESTAMP|NOT NULL|

설명

Spotify 검색 결과를 저장한다.

spotify_id를 저장하므로 같은 노래가 여러 번 저장되지 않는다.

---

# 3. trips

|컬럼|타입|옵션|
|----|----|----|
|id|UUID|PK|
|user_id|UUID|FK|
|title|VARCHAR(100)|NOT NULL|
|description|TEXT|NULL|
|cover_image|TEXT|NULL|
|start_date|DATE|NULL|
|end_date|DATE|NULL|
|created_at|TIMESTAMP|NOT NULL|
|updated_at|TIMESTAMP|NOT NULL|

설명

사용자가 만든 여행

Memory 여러 개를 포함할 수 있다.

---

# 4. memories

|컬럼|타입|옵션|
|----|----|----|
|id|UUID|PK|
|user_id|UUID|FK|
|trip_id|UUID|FK NULL|
|song_id|UUID|FK|
|title|VARCHAR(100)|NOT NULL|
|content|TEXT|NOT NULL|
|place_name|VARCHAR(255)|NOT NULL|
|address|TEXT|NULL|
|latitude|DOUBLE PRECISION|NOT NULL|
|longitude|DOUBLE PRECISION|NOT NULL|
|emotion|VARCHAR(30)|NULL|
|weather|VARCHAR(30)|NULL|
|visited_at|TIMESTAMP|NOT NULL|
|created_at|TIMESTAMP|NOT NULL|
|updated_at|TIMESTAMP|NOT NULL|

설명

서비스의 핵심 데이터

모든 추억은

- 사용자
- 노래
- 장소

와 연결된다.

trip은 선택사항이다.

---

# 5. photos

|컬럼|타입|옵션|
|----|----|----|
|id|UUID|PK|
|memory_id|UUID|FK|
|image_url|TEXT|NOT NULL|
|display_order|INT|DEFAULT 0|
|created_at|TIMESTAMP|NOT NULL|

설명

추억 하나에 사진 여러 장 저장 가능

사진은 Supabase Storage URL을 저장한다.

---

# 6. tags

|컬럼|타입|옵션|
|----|----|----|
|id|UUID|PK|
|name|VARCHAR(30)|UNIQUE|

예시

- 여행
- 친구
- 가족
- 봄
- 여름
- 바다
- 드라이브

---

# 7. memory_tags

|컬럼|타입|옵션|
|----|----|----|
|memory_id|UUID|FK|
|tag_id|UUID|FK|

복합 PK

(memory_id, tag_id)

---

# Index

users(email)

users(firebase_uid)

songs(spotify_id)

memories(user_id)

memories(song_id)

memories(trip_id)

photos(memory_id)

tags(name)

---

# Storage

Supabase Storage

profile-images/

memory-images/

---

# 외부 API

Firebase Authentication

Spotify Web API

Kakao Map API

---

# 데이터 흐름

사용자 로그인

↓

Firebase 인증

↓

추억 작성

↓

Spotify 검색

↓

노래 선택

↓

지도 선택

↓

사진 업로드

↓

Memory 저장

↓

Calendar / Map / Timeline 조회

---

# 향후 확장

AI 회상 기능

AI 플레이리스트 추천

감정 분석

친구 공유

댓글

좋아요

공개/비공개

통계 기능

검색 기능

PWA 지원
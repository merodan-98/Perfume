# ERD-v2.md

# Perfume ERD

## 프로젝트

Perfume

> 음악과 함께 추억을 기록하는 아카이브 서비스

---

# ERD

```text
                     ┌──────────────┐
                     │    Users     │
                     ├──────────────┤
                     │ id (PK)      │
                     │ firebase_uid │
                     │ email        │
                     │ nickname     │
                     │ profile_img  │
                     │ created_at   │
                     │ updated_at   │
                     └──────┬───────┘
                            │1
                ┌───────────┴────────────┐
                │                        │
                │N                       │N
        ┌───────▼────────┐      ┌────────▼────────┐
        │     Trips       │      │    Memories     │
        ├─────────────────┤      ├─────────────────┤
        │ id (PK)         │      │ id (PK)         │
        │ user_id (FK)    │      │ user_id (FK)    │
        │ title           │      │ trip_id (FK)    │
        │ description     │      │ song_id (FK)    │
        │ cover_image     │      │ content         │
        │ start_date      │      │ place_name      │
        │ end_date        │      │ address         │
        │ created_at      │      │ latitude        │
        │ updated_at      │      │ longitude       │
        └───────┬─────────┘      │ emotion         │
                │1               │ weather         │
                │                │ visited_at      │
                │                │ created_at      │
                │                │ updated_at      │
                │                └──────┬──────────┘
                │                       │
                │                       │N
                │                       │
                │               ┌───────▼────────┐
                │               │     Photos     │
                │               ├────────────────┤
                │               │ id (PK)        │
                │               │ memory_id (FK) │
                │               │ image_url      │
                │               │ display_order  │
                │               │ created_at     │
                │               └────────────────┘
                │
                │
                │
        ┌───────▼────────┐
        │     Songs      │
        ├────────────────┤
        │ id (PK)        │
        │ spotify_id     │
        │ title          │
        │ artist         │
        │ album          │
        │ album_image    │
        │ preview_url    │
        │ external_url   │
        │ created_at     │
        └───────┬────────┘
                │
                │N
                │
        ┌───────▼────────┐
        │ Memory_Tags    │
        ├────────────────┤
        │ memory_id (FK) │
        │ tag_id (FK)    │
        └───────┬────────┘
                │
                │N
                │
        ┌───────▼────────┐
        │     Tags       │
        ├────────────────┤
        │ id (PK)        │
        │ name           │
        └────────────────┘
```

---

# 관계

## User

User 1 : N Trip

한 명의 사용자는 여러 여행을 만들 수 있다.

---

User 1 : N Memory

한 명의 사용자는 여러 추억을 기록할 수 있다.

---

## Trip

Trip 1 : N Memory

여행 하나에는 여러 추억이 포함된다.

Memory는 여행 없이도 작성할 수 있으므로 trip_id는 NULL 허용이다.

---

## Song

Song 1 : N Memory

하나의 노래는 여러 추억에서 사용될 수 있다.

Memory는 반드시 하나의 Song을 가진다.

---

## Memory

Memory 1 : N Photo

한 개의 추억에는 여러 장의 사진이 저장될 수 있다.

---

Memory N : M Tag

Memory 하나에는 여러 Tag가 있다.

Tag 하나는 여러 Memory에서 사용된다.

이를 위해 Memory_Tag 테이블을 사용한다.

---

# 엔티티 관계

User

↓

Trip

↓

Memory

↓

Photo

---

Song

↓

Memory

---

Tag

↓

Memory

---

# 외부 서비스

Firebase Authentication

↓

Users

---

Spotify API

↓

Songs

---

Kakao Map API

↓

Memory(Location)

---

Supabase Storage

↓

Photos

---

# 저장 흐름

사용자 로그인

↓

Firebase

↓

노래 검색 (Spotify)

↓

노래 선택

↓

장소 선택

↓

사진 업로드

↓

Memory 저장

↓

Calendar

↓

Map

↓

Timeline

---

# 설계 원칙

1.

노래는 반드시 선택해야 한다.

(song_id NOT NULL)

---

2.

Trip은 선택사항이다.

---

3.

사진은 여러 장 저장 가능하다.

---

4.

Song 정보는 중복 저장하지 않는다.

spotify_id를 기준으로 관리한다.

---

5.

사진 파일은 DB가 아닌

Supabase Storage에 저장한다.

DB에는 URL만 저장한다.

---

6.

Memory는 서비스의 핵심 엔티티이다.

모든 기능은 Memory를 중심으로 연결된다.
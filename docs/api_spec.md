# API 명세서 v2

## 프로젝트

Perfume

> 음악과 함께 추억을 기록하는 아카이브 서비스

---

# Base URL

/api

---

# 인증

Firebase Authentication

Authorization Header

Authorization: Bearer {Firebase ID Token}

개발 단계에서는 Security PermitAll

배포 단계에서는 Firebase Admin SDK 인증 적용

---

# User API

## 회원 생성

POST /users

설명

Firebase 로그인 후 최초 1회 호출

Request

{
  "firebaseUid": "...",
  "email": "...",
  "nickname": "..."
}

Response

201 Created

{
  "id": "...",
  "nickname": "...",
  "email": "..."
}

---

## 내 정보 조회

GET /users/me

Response

200 OK

{
  "id": "...",
  "nickname": "...",
  "email": "...",
  "profileImage": "..."
}

---

## 회원 정보 수정

PATCH /users/me

Request

{
  "nickname":"새 닉네임",
  "profileImage":"..."
}

---

# Song API

## Spotify 노래 검색

GET /songs/search?keyword=

예시

GET /songs/search?keyword=APT

Response

[
  {
    "spotifyId":"...",
    "title":"APT",
    "artist":"ROSÉ, Bruno Mars",
    "album":"APT",
    "albumImage":"...",
    "previewUrl":"...",
    "externalUrl":"..."
  }
]

설명

Spotify API를 호출한다.

DB에는 저장하지 않는다.

---

## Song 저장

POST /songs

설명

사용자가 선택한 노래를 DB에 저장

이미 존재하면 기존 Song 반환

Request

{
    "spotifyId":"...",
    "title":"...",
    "artist":"...",
    "album":"...",
    "albumImage":"...",
    "previewUrl":"...",
    "externalUrl":"..."
}

Response

201 Created

{
    "id":"..."
}

---

## Song 조회

GET /songs/{id}

---

# Trip API

## 여행 생성

POST /trips

Request

{
    "title":"부산 여행",
    "description":"여름 휴가",
    "startDate":"2026-07-10",
    "endDate":"2026-07-12"
}

---

## 여행 목록 조회

GET /trips

---

## 여행 상세 조회

GET /trips/{id}

---

## 여행 수정

PATCH /trips/{id}

---

## 여행 삭제

DELETE /trips/{id}

---

# Memory API

## 추억 생성

POST /memories

Request

{
    "songId":"...",
    "tripId":"...",
    "content":"...",
    "placeName":"광안리",
    "address":"...",
    "latitude":35.153,
    "longitude":129.118,
    "emotion":"HAPPY",
    "weather":"SUNNY",
    "visitedAt":"2026-07-14T18:30:00"
}

Response

201 Created

{
    "memoryId":"..."
}

---

## 추억 수정

PATCH /memories/{id}

---

## 추억 삭제

DELETE /memories/{id}

---

## 추억 상세조회

GET /memories/{id}

---

## 내 추억 목록

GET /memories

Query Parameter

page

size

sort

tripId

emotion

tag

Response

Page<Memory>

---

## 지도 조회

GET /memories/map

Response

[
    {
        "memoryId":"...",
        "placeName":"광안리",
        "latitude":35.15,
        "longitude":129.11,
        "songTitle":"APT"
    }
]

---

## 캘린더 조회

GET /memories/calendar

Response

[
    {
        "date":"2026-07-14",
        "count":3
    }
]

---

## 타임라인 조회

GET /memories/timeline

---

# Photo API

## 사진 업로드

POST /photos

Multipart File

Response

{
    "imageUrl":"..."
}

설명

Supabase Storage 업로드

---

## Memory 사진 등록

POST /memories/{id}/photos

Request

{
    "imageUrls":[
        "...",
        "...",
        "..."
    ]
}

---

## 사진 삭제

DELETE /photos/{id}

---

# Tag API

## 태그 목록

GET /tags

---

## 태그 생성

POST /tags

---

# Search API

## 전체 검색

GET /search

Query

keyword

검색 대상

- Song
- Memory
- Place
- Tag

---

# Statistics API

## 가장 많이 들은 아티스트

GET /statistics/artists

---

## 가장 많이 기록한 노래

GET /statistics/songs

---

## 감정 통계

GET /statistics/emotions

---

## 월별 추억 개수

GET /statistics/monthly

---

# Error Response

400

{
    "code":"BAD_REQUEST",
    "message":"..."
}

401

{
    "code":"UNAUTHORIZED",
    "message":"..."
}

403

{
    "code":"FORBIDDEN",
    "message":"..."
}

404

{
    "code":"NOT_FOUND",
    "message":"..."
}

500

{
    "code":"INTERNAL_SERVER_ERROR",
    "message":"..."
}
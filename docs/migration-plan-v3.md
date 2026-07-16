# migration-plan-v3.md

> **Project** : Perfume
>
> **Version** : v3.0
>
> **Last Updated** : 2026-07-13

---

# 1. 프로젝트 개요

## 서비스 소개

Perfume는 사용자가 특정 장소에서 들었던 음악과 추억을 기록하고, 시간이 지난 뒤 같은 장소를 다시 방문했을 때 그 순간을 다시 떠올릴 수 있도록 도와주는 위치 기반 음악 다이어리 서비스이다.

기존 JSP 기반 프로젝트를 최신 웹/모바일 환경으로 마이그레이션하여 유지보수성과 확장성을 향상시키는 것을 목표로 한다.

---

# 2. 마이그레이션 목표

## 기존 시스템(JSP)

- JSP + Servlet
- MySQL
- Session 로그인
- JavaScript
- Kakao Maps API

---

## 신규 시스템

- React(Web)
- React Native(Expo)
- Spring Boot
- PostgreSQL(Supabase)
- Firebase Auth
- Firebase Storage
- Firebase Cloud Messaging
- PostGIS

---

# 3. 마이그레이션 목표

## 기능 유지

기존 기능은 모두 동일하게 제공한다.

- 회원가입
- 로그인
- 로그아웃
- 프로필 관리
- 추억 작성
- 추억 수정
- 추억 삭제
- 지도 조회
- 장소 검색

---

## 기능 개선

기존 프로젝트에서 부족했던 기능을 추가한다.

- 사진 업로드
- 여행 기능
- 협업 여행
- 위치 기반 알림
- 모바일 앱 지원

---

# 4. 시스템 아키텍처

```text
                 +----------------------+
                 |   React Web          |
                 +----------+-----------+
                            |
                            |
                 +----------v-----------+
                 | Spring Boot API      |
                 +----------+-----------+
                            |
        +-------------------+-------------------+
        |                   |                   |
        |                   |                   |
+-------v------+   +---------v------+   +--------v---------+
| PostgreSQL   |   | Firebase Auth  |   | Firebase Storage |
| + PostGIS    |   +----------------+   +------------------+
|
|
+----------------+
|
|
+---------------------+
| Firebase FCM        |
+---------------------+

External APIs

- Spotify
- YouTube
- Kakao Local API
- OpenWeather API
```

---

# 5. 기술 스택

## Frontend

### Web

- React
- TypeScript
- Vite
- React Router
- TanStack Query
- Zustand

### Mobile

- React Native
- Expo
- React Navigation
- Expo Location

---

## Backend

- Spring Boot 3
- Spring Security
- Spring Data JPA
- Firebase Admin SDK

---

## Database

- PostgreSQL
- PostGIS

---

## Storage

- Firebase Storage

---

## Authentication

- Firebase Authentication

---

## Push

- Firebase Cloud Messaging

---

# 6. 인증 구조 변경

## 기존

```text
Client

↓

JSP

↓

Session 생성

↓

MySQL
```

문제점

- 모바일 사용 어려움
- 서버 확장 어려움
- Session 의존

---

## 변경 후

```text
Client

↓

Firebase Login

↓

Firebase ID Token

↓

Spring Boot

↓

Firebase Admin SDK 검증

↓

Database
```

장점

- JWT 기반
- 모바일 지원
- 서버 Stateless
- 확장성 향상

---

# 7. DB 마이그레이션

## 기존

MySQL

```
users

songs

memories
```

---

## 변경

PostgreSQL

```
users

songs

memories

memory_photos

trips

trip_members

trip_invitations

notification_settings

notification_logs
```

---

## 변경 사항

### Songs

사용자별 저장

↓

전역 Song Catalog

---

### Memories

추가 컬럼

- geography(Point)
- weather
- weather_temp
- trip_id

---

### Users

추가

Firebase UID

---

# 8. API 변경

기존

```
JSP View

↓

Servlet

↓

DAO
```

↓

변경

```
React

↓

REST API

↓

Service

↓

Repository

↓

Database
```

---

# 9. 인증 마이그레이션

기존

```
username

password

↓

Session
```

↓

변경

```
Firebase

↓

JWT

↓

Spring Security
```

비밀번호는 Firebase에서 관리한다.

---

# 10. 파일 저장 구조

기존

```
Tomcat

uploads/
```

↓

변경

```
Firebase Storage
```

장점

- CDN
- 백업
- 모바일 지원

---

# 11. 지도

기존

Kakao Maps

유지

추가

PostGIS

활용

기능

- 반경 검색
- 거리 계산
- 근처 추억 검색

---

# 12. 기능 마이그레이션

| 기능 | 상태 |
|--------|--------|
| 회원가입 | 유지 |
| 로그인 | 유지 |
| 추억 CRUD | 유지 |
| 지도 | 유지 |
| 장소 검색 | 유지 |
| 사진 | 신규 |
| 여행 | 신규 |
| 협업 | 신규 |
| 알림 | 신규 |

---

# 13. 개발 단계

## Phase 0

프로젝트 생성

- Git Repository
- Monorepo
- Spring Boot
- React
- React Native

---

## Phase 1

DB 구축

- PostgreSQL
- Migration
- JPA

---

## Phase 2

인증

- Firebase
- Spring Security

---

## Phase 3

핵심 API

- User
- Song
- Memory
- Trip

---

## Phase 4

Web

React MVP

---

## Phase 5

Mobile

React Native MVP

---

## Phase 6

사진

Storage

---

## Phase 7

여행

협업

---

## Phase 8

근처 알림

FCM

PostGIS

---

## Phase 9

배포

---

# 14. 배포 구조

## Web

Vercel

---

## Backend

Railway

또는

AWS EC2

---

## Database

Supabase

---

## Storage

Firebase Storage

---

## Push

Firebase FCM

---

# 15. 개발 환경

## Local

- localhost
- Docker(PostgreSQL)
- Firebase Emulator(Optional)

---

## Dev

개발 서버

테스트 API

---

## Production

운영 서버

실서비스

---

# 16. 장애 대응

## Firebase 장애

로그인 불가

↓

사용자 안내

---

## Spotify 장애

노래 검색 실패

↓

직접 입력 허용

---

## Weather API 장애

날씨 저장 생략

↓

추억은 정상 저장

---

## Kakao API 장애

GPS 좌표만 저장

↓

장소명은 사용자가 입력

---

## Storage 장애

사진 저장 실패

↓

추억은 저장

↓

사진만 재업로드

---

# 17. 보안

- HTTPS
- Firebase JWT
- Spring Security
- SQL Injection 방지
- XSS 방지
- 입력값 Validation
- Rate Limit
- CORS 설정

---

# 18. 성능 최적화

- GIST Index
- Pagination
- Lazy Loading
- 이미지 CDN
- Query 최적화
- TanStack Query Cache

---

# 19. 테스트

## Backend

- Unit Test
- Integration Test

---

## Frontend

- Component Test

---

## E2E

- 로그인
- 추억 작성
- 사진 업로드
- 여행 생성

---

# 20. 예상 일정

| 단계 | 기간 |
|--------|--------|
| 프로젝트 초기 설정 | 1주 |
| DB 구축 | 1주 |
| 인증 | 1주 |
| API 개발 | 2주 |
| React Web | 2주 |
| React Native | 2주 |
| 사진 기능 | 1주 |
| 여행 기능 | 1주 |
| 알림 기능 | 1주 |
| 테스트 및 배포 | 1주 |

총 예상 기간

**약 13주 (1인 개발 기준)**

---

# 21. 마이그레이션 완료 기준

다음 조건을 모두 만족하면 마이그레이션이 완료된 것으로 판단한다.

- 기존 JSP 기능 100% 이관
- React Web 정상 동작
- React Native 정상 동작
- Firebase 인증 적용
- PostgreSQL 이전 완료
- 사진 업로드 가능
- 지도 기능 정상
- 여행 기능 정상
- 주요 API 테스트 완료
- 운영 환경 배포 완료

---

# 22. 향후 로드맵

## v1.5

- 공유 카드
- 여행 관리 개선

---

## v2.0

- 협업 여행
- 근처 추억 알림
- 친구 초대

---

## v3.0

- AI 추억 요약
- 감정 분석
- 음악 추천
- 의미 기반 검색(pgvector)
- Apple Music 지원
- 공개 추억 피드
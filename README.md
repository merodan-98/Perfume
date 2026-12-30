# Perfume

> 음악은 그 순간의 기억을 다시 불러온다.
>
> 음악과 장소를 통해 추억을 기록하고 회상하는 서비스

![Java](https://img.shields.io/badge/Java-21-ED8B00)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.7-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28)
![Supabase](https://img.shields.io/badge/Supabase-3FCF8E)
![Maven](https://img.shields.io/badge/Maven-C71A36)

## 1. 프로젝트 소개

Perfume은 특정 음악을 들었던 순간의 장소, 사진,
메모를 함께 기록하고 다시 회상할 수 있는
위치 기반 음악 다이어리 서비스입니다.

단순히 일상을 기록하는 것을 넘어,
음악과 장소를 매개로 개인의 추억을 연결하고
다양한 방식으로 다시 만나볼 수 있도록 개발하고 있습니다.

- 개발 형태: 개인 프로젝트
- 개발 기간: 2026.07 ~ 진행 중
- 개발 인원: 1명
- 개발 목표: React 웹 및 React Native 모바일 앱 출시

## 2. 개발 배경

특정 음악을 들었을 때 과거에 방문했던 장소나
당시의 기억이 자연스럽게 떠오르는 경험에서 시작했습니다.

기존의 음악 스트리밍 서비스는 음악 감상에,
일기 서비스는 일상 기록에 집중하고 있습니다.

Perfume은 음악, 장소, 날짜, 사진, 메모를
하나의 추억으로 연결하여 개인만의 음악 기록을
만들 수 있도록 기획했습니다.

## 3. 주요 기능

### 사용자 관리

- Firebase Authentication 기반 사용자 인증
- Firebase 계정과 서비스 회원 정보 연동
- 회원 정보 조회 및 수정
- 최근 인증 검증을 통한 안전한 회원 탈퇴
- 회원 탈퇴 실패 시 자동 재시도

### 음악 및 장소 검색

- iTunes Search API 기반 음악 검색
- Kakao Local API 기반 장소 검색
- 음악 정보 중복 저장 방지
- 장소명, 주소 및 위도·경도 정보 활용

※ 음악 검색 기능만 제공하며 실제 음악 재생은 지원하지 않습니다.

### 추억 기록

- 음악, 장소, 방문 날짜, 메모 저장
- 추억 생성, 조회, 수정, 삭제
- 즐겨찾기
- 사진 업로드 및 삭제
- 추억당 최대 3장, 사진당 최대 5MB
- JPEG, PNG, WebP 지원

### 추억 검색 및 관리

- 키워드 검색
- 음악별 및 장소별 필터링
- 방문 기간 필터링
- 즐겨찾기 및 사진 유무 필터링
- 방문일 및 작성일 기준 정렬
- 페이지네이션

### 컬렉션

- 여행 및 테마별 추억 관리
- 컬렉션 생성, 조회, 수정, 삭제
- 하나의 추억을 여러 컬렉션에 등록
- 컬렉션 삭제 시 기존 추억 유지

### 캘린더 및 지도

- 날짜별 추억 기록 조회
- 월별 캘린더 조회
- 지도 영역 내 추억 조회
- 현재 위치를 기준으로 주변 추억 반경 검색

## 4. Perfume의 핵심 기능

### Music Timeline

특정 음악과 연결된 추억을 시간순으로 조회합니다.

같은 음악이 서로 다른 시기와 장소에서
어떤 추억으로 기록되었는지 확인할 수 있습니다.

### Place Soundtrack

특정 장소에서 기록한 음악들을 모아
개인만의 장소별 사운드트랙을 제공합니다.

예를 들어 제주도에서 기록한 추억을 기반으로
그 장소와 연결된 음악을 확인할 수 있습니다.

### Life Soundtrack

월간 및 연간 추억 기록을 분석하여
개인만의 음악 기록 결산을 제공합니다.

- 전체 추억 수
- 기록한 음악 수
- 방문한 장소 수
- 가장 많은 추억이 담긴 음악 TOP 5
- 아티스트 TOP 5
- 장소 TOP 5
- 기간별 추억 기록 통계

음악 재생 횟수가 아닌 실제 추억 기록을
기준으로 통계를 제공합니다.

### Memory Recall

과거의 추억을 다시 발견할 수 있는 기능입니다.

- 과거의 오늘과 같은 날짜에 기록한 추억
- 무작위로 선택한 과거 추억

## 5. 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.0.7 |
| ORM | Spring Data JPA, Hibernate |
| Database | Supabase PostgreSQL |
| Storage | Supabase Storage |
| Authentication | Firebase Authentication, Firebase Admin SDK |
| Security | Spring Security |
| External API | iTunes Search API, Kakao Local API |
| HTTP Client | RestTemplate |
| API Documentation | Swagger, OpenAPI |
| Build Tool | Maven |
| Version Control | Git, GitHub |

### 프론트엔드 (개발 예정)

- React
- React Native
- Kakao Map
- Firebase Client SDK

## 6. 시스템 아키텍처

```mermaid
flowchart TD
    WEB["React Web (예정)"]
    APP["React Native (예정)"]
    SWAGGER["Swagger"]

    AUTH["Firebase Authentication"]
    API["Spring Boot REST API"]
    SECURITY["Spring Security"]
    SERVICE["Domain Service"]
    JPA["Spring Data JPA"]

    DB[("Supabase PostgreSQL")]
    STORAGE["Supabase Storage"]
    ITUNES["iTunes Search API"]
    KAKAO["Kakao Local API"]

    WEB --> AUTH
    APP --> AUTH

    WEB --> API
    APP --> API
    SWAGGER --> API

    API --> SECURITY
    SECURITY -->|"ID Token 검증"| AUTH
    SECURITY --> SERVICE

    SERVICE --> JPA
    JPA --> DB

    SERVICE --> STORAGE
    SERVICE --> ITUNES
    SERVICE --> KAKAO
```

## 7. 프로젝트 구조

도메인 중심 패키지 구조를 사용하여
기능별 책임을 분리하고 유지보수성을 높였습니다.

```text
com.perfume.perfume_api
├── common
├── config
├── exception
├── security
├── user
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   ├── service
│   └── deletion
├── song
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── external
│   ├── repository
│   └── service
├── memory
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
├── collection
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
├── place
│   ├── controller
│   ├── dto
│   ├── external
│   └── service
└── storage
    ├── entity
    ├── repository
    ├── scheduler
    └── service
```

## 8. 데이터베이스 설계

### 주요 테이블

| 테이블 | 설명 |
| --- | --- |
| users | 사용자 정보 |
| songs | 음악 정보 |
| memories | 추억 기록 |
| memory_photos | 추억 사진 정보 |
| collections | 여행 및 테마별 컬렉션 |
| collection_memories | 컬렉션과 추억의 연결 |
| account_deletion_jobs | 회원 탈퇴 작업 및 재시도 관리 |
| storage_deletion_jobs | Storage 파일 삭제 및 재시도 관리 |

### ERD

```mermaid
erDiagram
    USERS ||--o{ MEMORIES : creates
    SONGS ||--o{ MEMORIES : referenced_by
    MEMORIES ||--o{ MEMORY_PHOTOS : contains
    USERS ||--o{ COLLECTIONS : owns
    COLLECTIONS ||--o{ COLLECTION_MEMORIES : contains
    MEMORIES ||--o{ COLLECTION_MEMORIES : belongs_to

    USERS {
        UUID id PK
        VARCHAR firebase_uid UK
        VARCHAR email UK
        VARCHAR nickname
    }

    SONGS {
        UUID id PK
        VARCHAR provider
        VARCHAR provider_song_id
        VARCHAR title
        VARCHAR artist
        VARCHAR album
    }

    MEMORIES {
        UUID id PK
        UUID user_id FK
        UUID song_id FK
        TEXT memo
        VARCHAR place_name
        DOUBLE latitude
        DOUBLE longitude
        TIMESTAMPTZ visited_at
        BOOLEAN is_favorite
    }

    MEMORY_PHOTOS {
        UUID id PK
        UUID memory_id FK
        VARCHAR object_path UK
        INTEGER sort_order
    }

    COLLECTIONS {
        UUID id PK
        UUID user_id FK
        VARCHAR title
        TEXT description
    }

    COLLECTION_MEMORIES {
        UUID collection_id PK, FK
        UUID memory_id PK, FK
    }
```

위 ERD는 주요 서비스 도메인의 핵심 관계를 나타냅니다.
삭제 작업 관리 테이블과 일부 세부 컬럼은 생략했습니다.

### 설계 원칙

- 음악 정보와 추억 정보를 분리하여 데이터 중복 최소화
- UUID 기반 식별자 사용
- 외래 키 및 UNIQUE 제약조건을 통한 데이터 무결성 관리
- 컬렉션과 추억의 다대다 관계 구현
- 회원 및 추억 삭제 시 연관 데이터 처리
- 회원 및 파일 삭제 작업의 재시도 정보 별도 관리

## 9. 주요 API

모든 서비스 API는 Firebase ID Token 기반 인증을 사용합니다.

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/users` | 사용자 등록 및 연동 |
| GET | `/api/users/me` | 내 정보 조회 |
| PATCH | `/api/users/me` | 내 정보 수정 |
| DELETE | `/api/users/me` | 회원 탈퇴 |
| GET | `/api/songs/search` | 음악 검색 |
| GET | `/api/places/search` | 장소 검색 |
| POST | `/api/memories` | 추억 생성 |
| GET | `/api/memories` | 추억 목록 및 검색 |
| GET | `/api/memories/{id}` | 추억 상세 조회 |
| PUT | `/api/memories/{id}` | 추억 수정 |
| DELETE | `/api/memories/{id}` | 추억 삭제 |
| PATCH | `/api/memories/{id}/favorite` | 즐겨찾기 설정 |
| POST | `/api/memories/{memoryId}/photos` | 사진 업로드 |
| GET | `/api/memories/{memoryId}/photos` | 사진 조회 |
| DELETE | `/api/memories/{memoryId}/photos/{photoId}` | 사진 삭제 |
| GET | `/api/memories/calendar` | 캘린더 조회 |
| GET | `/api/memories/map` | 지도 영역 조회 |
| GET | `/api/memories/nearby` | 주변 추억 검색 |
| GET | `/api/memories/place-soundtrack` | 장소별 사운드트랙 |
| GET | `/api/memories/life-soundtrack` | 월간 및 연간 결산 |
| GET | `/api/memories/recall` | 과거 추억 회상 |
| POST | `/api/collections` | 컬렉션 생성 |
| GET | `/api/collections` | 컬렉션 목록 조회 |
| GET | `/api/collections/{id}` | 컬렉션 상세 조회 |
| PUT | `/api/collections/{id}` | 컬렉션 수정 |
| DELETE | `/api/collections/{id}` | 컬렉션 삭제 |
| POST | `/api/collections/{id}/memories` | 추억 연결 |
| GET | `/api/collections/{id}/memories` | 컬렉션 추억 조회 |
| DELETE | `/api/collections/{id}/memories/{memoryId}` | 추억 연결 해제 |

## 10. 기술적 문제 해결 경험

### 10.1 음악 데이터 중복 저장 개선

**문제**

동일한 음악으로 여러 추억을 작성하면
음악 정보가 추억마다 중복 저장되는 문제가 있었습니다.

**해결**

- Song과 Memory 엔티티 분리
- 음악 제공자와 제공자 음악 ID에 복합 UNIQUE 제약조건 적용
- 기존 음악 정보를 조회하여 재사용
- Memory에서 Song을 참조하도록 변경

**결과**

음악 정보의 중복을 제거하고 음악별 추억 조회와
통계 기능을 구현할 수 있는 데이터 구조를 확보했습니다.

### 10.2 사용자 인증 및 접근 권한 관리

**문제**

요청 데이터로 Firebase UID를 전달하는 방식은
다른 사용자의 UID를 입력할 수 있는 문제가 있었습니다.

**해결**

- Firebase Admin SDK를 이용한 ID Token 검증
- Spring Security 인증 객체에 Firebase UID 저장
- 인증된 UID를 기준으로 사용자 식별
- 추억 및 사진 조회 시 소유권 검증

**결과**

클라이언트가 임의로 전달한 사용자 ID 대신
검증된 인증 정보를 기준으로 접근 권한을 관리합니다.

### 10.3 회원 탈퇴 과정의 데이터 일관성 관리

**문제**

Firebase Authentication과 PostgreSQL은
하나의 데이터베이스 트랜잭션으로 처리할 수 없습니다.

탈퇴 도중 외부 서비스 오류가 발생하면
일부 데이터만 삭제될 수 있습니다.

**해결**

- 회원 탈퇴 작업 상태를 별도 테이블에 저장
- 실패 원인과 재시도 시간 관리
- 스케줄러 기반 자동 재시도
- 비관적 잠금을 통한 작업 중복 실행 방지
- 이미 삭제된 계정에 대한 재처리 대응

**결과**

외부 서비스 오류가 발생해도 작업 정보를 유지하고
이후 다시 처리할 수 있는 구조를 구현했습니다.

### 10.4 사진 파일과 데이터베이스의 일관성 관리

**문제**

사진 정보는 PostgreSQL에 저장되지만,
실제 이미지 파일은 Supabase Storage에 저장됩니다.

삭제 또는 업로드 과정이 실패하면
고아 파일이 남을 수 있습니다.

**해결**

- Storage 삭제 작업 및 재시도 관리
- 스케줄러 기반 고아 파일 탐색 및 정리
- 회원 탈퇴 및 추억 삭제 시 관련 사진 처리
- 비공개 Storage 버킷 사용
- Signed URL을 통한 제한된 사진 접근

**결과**

사진 정보와 실제 파일 간의 불일치를 줄이고
실패한 파일 삭제 작업을 다시 처리할 수 있도록 개선했습니다.

### 10.5 동적 검색과 페이지네이션

**문제**

검색 조건이 증가할수록 모든 조건의 조합에 대응하는
개별 Repository 메서드가 필요해지는 문제가 있었습니다.

**해결**

- JPA Specification 기반 동적 검색 조건 구성
- Pageable을 이용한 페이지네이션
- 복합 검색 조건 지원
- 날짜와 ID를 활용한 일관된 정렬 기준

**결과**

불필요한 검색 메서드 증가를 방지하고
사용자의 다양한 검색 조건을 하나의 API로 처리합니다.

### 10.6 서비스 책임 분리

**문제**

추억 관련 기능이 증가하면서 MemoryServiceImpl에
CRUD, 검색, 지도 조회, 통계 로직이 집중되었습니다.

**해결**

- MemoryServiceImpl: 추억 생성, 수정, 삭제
- MemoryQueryService: 검색, 캘린더, 지도 조회
- MemoryInsightService: 통계 및 추억 회상
- MemoryPhotoService: 사진 관리

**결과**

기능별 책임을 분리하고 기존 API 구조를 유지하면서
코드의 가독성과 유지보수성을 개선했습니다.

## 11. 실행 방법

### 요구 환경

- Java 21
- Maven Wrapper
- Supabase PostgreSQL 및 Storage
- Firebase 프로젝트
- Kakao REST API Key

### 환경변수 설정

인증 정보는 소스 코드에 직접 저장하지 않고
환경변수를 통해 관리합니다.

| 환경변수 | 설명 |
| --- | --- |
| POSTGRES_URL | PostgreSQL JDBC URL |
| POSTGRES_USERNAME | PostgreSQL 사용자명 |
| POSTGRES_PASSWORD | PostgreSQL 비밀번호 |
| SUPABASE_URL | Supabase 프로젝트 URL |
| SUPABASE_SECRET_KEY | Supabase 서버용 비밀 키 |
| GOOGLE_APPLICATION_CREDENTIALS | Firebase 서비스 계정 파일 경로 |
| KAKAO_REST_API_KEY | Kakao REST API 키 |

실행 전 Supabase 데이터베이스 스키마와
비공개 `memory-photos` Storage 버킷을 준비해야 합니다.

`database/migrations` 디렉터리에는
기존 데이터베이스에 대한 단계별 변경 SQL이 포함되어 있습니다.
현재는 초기 데이터베이스 구성 및 마이그레이션을 수동으로 관리합니다.

### 프로젝트 실행

Windows PowerShell 기준입니다.

```powershell
git clone https://github.com/merodan-98/Perfume.git
cd Perfume/backend/perfume-api

.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

### Swagger

서버 실행 후 아래 주소에서 API를 확인할 수 있습니다.

http://localhost:8080/swagger-ui.html

인증이 필요한 API는 Firebase ID Token을 발급받은 후
Swagger의 Authorize 기능을 통해 테스트할 수 있습니다.

## 12. 개발 진행 현황

### Backend

- [x] 프로젝트 초기 환경 구축
- [x] PostgreSQL 데이터베이스 연동
- [x] Firebase 사용자 인증
- [x] 회원 관리 및 탈퇴 처리
- [x] 음악 검색
- [x] 추억 CRUD
- [x] 사진 업로드 및 삭제
- [x] 즐겨찾기
- [x] 검색, 정렬, 필터링 및 페이지네이션
- [x] 컬렉션 관리
- [x] 캘린더 조회
- [x] 지도 및 반경 검색
- [x] 장소별 사운드트랙
- [x] 월간 및 연간 추억 결산
- [x] 오늘의 추억 및 랜덤 추억 회상
- [x] Kakao 장소 검색
- [x] 환경변수 기반 설정 관리
- [ ] 데이터베이스 인덱스 및 성능 검토
- [ ] 자동화 테스트 및 통합 테스트
- [ ] 프론트엔드 연동을 위한 CORS 설정
- [ ] 배포 환경 구성

### Frontend

- [ ] React 웹 개발
- [ ] React Native 앱 개발
- [ ] Firebase 로그인 연동
- [ ] 추억 기록 및 조회 화면
- [ ] 지도 및 캘린더 UI
- [ ] 추억 결산 화면
- [ ] 추억 공유 이미지 카드

### Future Roadmap

- [ ] 위치 기반 추억 알림
- [ ] Apple Watch 알림 연동
- [ ] Galaxy Watch 및 Wear OS 알림 연동
- [ ] 실제 서비스 배포

## 13. 개발 방향

Perfume은 기능의 개수를 늘리는 것보다
음악을 통해 추억을 기록하고 다시 회상하는
핵심 사용자 경험을 중요하게 생각합니다.

불필요한 추상화와 과도한 설계를 지양하고,
데이터 무결성, 보안, 유지보수성 및
실제 서비스 운영 가능성을 고려하여 개발하고 있습니다.
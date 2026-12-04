# 📚 Walking Library Backend — 걷기가 서재 「작가의 산책」

> KT AIVLE School AI 트랙 5차 미니프로젝트 · **3반 11조**
> AI 표지 생성을 지원하는 도서관리 시스템 — **백엔드 서버**

4차 미니프로젝트에서 만든 React 프론트엔드([walking_library](https://github.com/KT-AIVLE-miniProject-4th/walking_library))의 json-server를
**Spring Boot REST API 서버**로 교체하는 프로젝트입니다.

---

## 목차
1. [프로젝트 개요](#1-프로젝트-개요)
2. [팀 구성](#2-팀-구성-rr)
3. [기술 스택](#3-기술-스택)
4. [실행 방법](#4-실행-방법)
5. [ERD](#5-erd)
6. [API 명세](#6-api-명세)
7. [프론트엔드 연동](#7-프론트엔드-연동)
8. [일정](#8-일정)
9. [진행 현황](#9-진행-현황)

---

## 1. 프로젝트 개요

| 항목 | 내용 |
| --- | --- |
| 주제 | 걷기가 서재 "작가의 산책" — AI 표지 생성을 지원하는 도서관리 시스템 |
| 학습 목표 | Spring Boot 백엔드 서버 개발, REST API 설계·구현, JPA 데이터베이스 연동, 외부 API(OpenAI) 연동 |
| 중점 사항 | ① 4차 프론트엔드와 연동되는 백엔드 API 설계·구현 ② CRUD 기능의 완전한 구현 |

### 범위
- **필수**: 도서 CRUD, 도서 검색, AI 표지 이미지 생성 (API-01 ~ API-07)
- **추가**: 구글 로그인, 찜(좋아요), 댓글, 마이페이지 — 필수 기능 완료 후 진행

---

## 2. 팀 구성 (R&R)

| 이름 | 팀 역할 | 개발 담당 |
| --- | --- | --- |
| 전용제 | 조장 | 통합, 예외 처리 |
| 신희진 | 발표자 | 백엔드 개발 2 |
| 박주영 | 검토 담당 | AI, Frontend 연동 |
| 이준혁 | PPT 제작 | 백엔드 개발 1 |
| 김건우 | 서기 | PM |
| 홍수진 | 타임키퍼 | 백엔드 개발 3 |

---

## 3. 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 4.2, Spring MVC (REST API) |
| ORM | Spring Data JPA (Hibernate) |
| DB | H2 (인메모리, `jdbc:h2:mem:bookdb`) |
| 기타 | Lombok, Bean Validation |
| Build | Gradle |
| Frontend | React 19 · Vite · fetch ([4차 저장소](https://github.com/KT-AIVLE-miniProject-4th/walking_library)) |
| AI | OpenAI 이미지 생성 API |
| 협업 | GitHub, Notion, ERDCloud |

---

## 4. 실행 방법

```bash
# 서버 실행 (http://localhost:8080)
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

| 항목 | 값 |
| --- | --- |
| 서버 주소 | `http://localhost:8080` |
| H2 콘솔 | `http://localhost:8080/h2-console` |
| JDBC URL | `jdbc:h2:mem:bookdb` (사용자 `sa`, 비밀번호 없음) |

> 인메모리 DB + `ddl-auto: create` 설정이라 **서버를 재시작하면 데이터가 초기화**됩니다.

---

## 5. ERD

```mermaid
erDiagram
    MEMBERS ||--o{ BOOK : "작성"
    MEMBERS ||--o{ LIKES : "찜"
    BOOK ||--o{ LIKES : "받은 찜"
    MEMBERS ||--o{ COMMENT : "작성"
    BOOK ||--o{ COMMENT : "달린 댓글"

    MEMBERS {
        BIGINT id PK
        VARCHAR username "필수, 구글에서 받아옴, 수정 가능"
        VARCHAR email "필수, 구글에서 받아옴, 수정 불가"
        VARCHAR provider_id "구글이 주는 고유번호"
        VARCHAR provider "로그인 제공자"
        INT birthyear "nullable, 수정 가능"
        VARCHAR gender "nullable, 수정 가능"
        TIMESTAMP created_at "자동"
        TIMESTAMP updated_at "nullable, 자동"
    }
    BOOK {
        BIGINT id PK
        BIGINT members_id FK "작성자"
        VARCHAR title
        VARCHAR author
        VARCHAR genre
        TEXT content
        TEXT cover_image_url "AI 표지"
        TIMESTAMP created_at "자동"
        TIMESTAMP updated_at "nullable, 자동"
    }
    LIKES {
        BIGINT id PK
        BIGINT members_id FK "찜한 회원"
        BIGINT book_id FK "찜한 도서"
    }
    COMMENT {
        BIGINT id PK
        BIGINT members_id FK "작성자"
        BIGINT book_id FK "댓글이 달린 도서"
        TEXT text "필수"
        TIMESTAMP created_at "자동"
        TIMESTAMP updated_at "nullable, 자동"
    }
```

### 관계

| 관계 | 카디널리티 | 설명 |
| --- | --- | --- |
| MEMBERS – BOOK | 1 : N | 회원은 책을 0권 이상 작성, 책의 작성자는 1명 |
| MEMBERS – LIKES | 1 : N | 회원은 찜을 0개 이상 |
| BOOK – LIKES | 1 : N | 책은 찜을 0개 이상 받음 |
| MEMBERS – COMMENT | 1 : N | 회원은 댓글을 0개 이상 작성 |
| BOOK – COMMENT | 1 : N | 책에는 댓글이 0개 이상 달림 |

- **LIKES**는 MEMBERS와 BOOK의 **N : M 관계를 풀어낸 중간 테이블**입니다. `(members_id, book_id)` 유니크 제약으로 중복 찜을 막고, 찜 수는 별도 필드 없이 행 개수로 셉니다.
- **MEMBERS**는 `(provider, provider_id)` 유니크 제약으로 같은 구글 계정의 중복 가입을 막습니다.

---

## 6. API 명세

### 필수 — 도서 · AI 표지

| API ID | 기능 | Method | Endpoint | 성공 응답 |
| --- | --- | --- | --- | --- |
| API-01 | 전체 도서 조회 | GET | `/books` | 200, 도서 목록 |
| API-02 | 특정 도서 조회 | GET | `/books/{id}` | 200, 도서 |
| API-03 | 도서 등록 | POST | `/books` | 201, 등록된 도서 |
| API-04 | 도서 수정 | PATCH | `/books/{id}` | 200, 수정된 도서 |
| API-05 | 도서 삭제 | DELETE | `/books/{id}` | 204 |
| API-06 | AI 표지 이미지 생성 | POST | `/covers/generate` | 200, 이미지 URL |
| API-07 | 도서 검색 | GET | `/books?keyword={keyword}` | 200, 도서 목록 |

**공통 규칙**
- 요청·응답 JSON 필드는 프론트엔드에 맞춰 **camelCase**를 사용합니다 (`coverImageUrl`, `createdAt`, `updatedAt`).
- 수정은 **PATCH**이며, 바뀐 필드만 보냅니다.
- `createdAt`, `updatedAt`은 서버가 자동으로 기록합니다.
- 오류 응답: 필수값 누락 `400`, 없는 도서 `404`, 서버 오류 `500`.

**도서(Book) 응답 예시**
```json
{
  "id": 1,
  "title": "별빛 아래의 서점",
  "author": "홍길동",
  "genre": "에세이",
  "content": "바다가 보이는 마을, 밤에만 문을 여는 서점이 있다.",
  "coverImageUrl": "",
  "createdAt": "2026-12-04T09:00:00",
  "updatedAt": "2026-12-04T09:00:00"
}
```

### 추가 — 로그인 · 찜 · 댓글 (예정)

필수 기능이 끝난 뒤 설계를 확정합니다.
- 구글 로그인, 내 정보 조회·수정 (성별·출생연도 입력 폼)
- 찜하기 / 찜 취소 / 내 찜 목록
- 댓글 목록 · 작성 · 수정 · 삭제 (닉네임, 작성 시간, 내용 표시)
- 마이페이지: 내가 작성한 글, 찜 목록, 내 정보 수정

---

## 7. 프론트엔드 연동

4차 프론트엔드는 서버 주소를 `src/api/config.js`의 `API_URL` 하나로 관리합니다.

```js
// 변경 전 (json-server)
export const API_URL = 'http://localhost:3000';
// 변경 후 (Spring Boot)
export const API_URL = 'http://localhost:8080';
```

- 백엔드는 프론트엔드 개발 서버(`http://localhost:5173`)의 요청을 허용하도록 **CORS 설정(WebConfig)**이 필요합니다.
- OpenAI API Key는 서버·파일·DB에 저장하지 않고, 화면의 입력값을 요청에 담아 전달합니다.

---

## 8. 일정

| 일차 | 내용 |
| --- | --- |
| 1일차 (12.04) | R&R 확정, 4차 프론트엔드 분석, ERD · API 정의서 작성 및 확정, Spring Boot 프로젝트 생성, Entity · Repository · Service · Controller 골격, CORS 설정, Git 초기 커밋 |

---

## 9. 진행 현황

| 항목 | 상태 |
| --- | --- |
| Spring Boot 프로젝트 생성 | ✅ 완료 |
| Entity — Book, Member, Likes | ✅ 완료 |
| Entity — Comment | ⏳ 예정 |
| Repository · Service · Controller | ⏳ 예정 |
| CORS 설정 (WebConfig) | ⏳ 예정 |
| AI 표지 생성 연동 | ⏳ 예정 |

# 📚 책임 — Backend

> KT AIVLE School AI 트랙 5차 미니프로젝트 · **3반 11조**
> ; 당신의 이야기를 책으로, 책임.

**책임**은 누구나 글을 책으로 등록하고 작가가 될 수 있는 창작 플랫폼입니다.
이 저장소는 4차 미니프로젝트에서 만든 React 프론트엔드([walking_library](https://github.com/KT-AIVLE-miniProject-4th/walking_library))의 json-server를
**Spring Boot REST API 서버**로 교체하는 백엔드 프로젝트입니다.

**README 작성: [amugeona0159](https://github.com/amugeona0159)**

---

## 현재 구현 상태

현재 코드에는 Book·Members·Likes 엔티티와 Repository, Controller 라우트, Service 골격, CORS 설정이 있습니다. **Service 메서드는 아직 대부분 `null`·`0`·`false`를 반환하거나 비어 있으므로 API 경로가 있어도 실제 도서 CRUD·회원·찜 기능은 동작하지 않습니다.** Google OAuth, AI 표지 생성, 댓글 및 공통 예외 처리도 아직 구현되지 않았습니다. 아래 ERD·API·응답 예시·상태 코드는 **구현을 위한 설계 및 목표**로 읽어 주세요.

| 구분 | 현재 상태 |
| --- | --- |
| 엔티티·Repository | Book, Members, Likes 골격 작성 |
| Controller | 도서, 회원, 찜 경로 매핑 작성 |
| Service | 구현 예정 |
| CORS | `http://localhost:5173` 허용 설정 완료 |
| 인증·표지 생성·댓글 | 구현 예정 |

---

## 목차
0. [현재 구현 상태](#현재-구현-상태)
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
| 주제 | 책임 — AI 표지 생성을 지원하는 도서관리 시스템 |
| 학습 목표 | Spring Boot 백엔드 서버 개발, REST API 설계·구현, JPA 데이터베이스 연동, 외부 API(OpenAI) 연동 |
| 중점 사항 | ① 4차 프론트엔드와 연동되는 백엔드 API 설계·구현 ② CRUD 기능의 완전한 구현 |

### 범위
| 구분 | 기능 | API |
| --- | --- | --- |
| 인증·회원 | 구글 소셜 로그인, 로그아웃, 내 정보 조회·수정, 회원 탈퇴 | AUTH-01 ~ 03, MEMBER-01 ~ 03 |
| 도서 | 도서 CRUD, 검색, 내가 작성한 도서, AI 표지 이미지 생성 | BOOK-01 ~ 08 |
| 찜 | 찜 등록·취소, 찜 개수, 내가 찜한 도서, 찜 여부 | LIKE-01 ~ 05 |
| 댓글 | ERD 설계 완료, API는 추후 정의 | — |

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
| 인증 (예정) | Google OAuth 2.0 소셜 로그인 |
| 기타 | Lombok, Bean Validation |
| Build | Gradle |
| Frontend | React 19 · React Router 7 · Vite 8 · fetch ([4차 저장소](https://github.com/KT-AIVLE-miniProject-4th/walking_library)) |
| AI (예정) | OpenAI 이미지 생성 API (`gpt-image-2`) |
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

> 아래 COMMENT는 설계안입니다. 현재 코드에는 Comment 엔티티가 없습니다.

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

> 아래 표는 개발 목표입니다. 도서·회원·찜의 Controller 경로만 존재하고 Service 로직은 미구현입니다. AUTH-01~03과 BOOK-08은 Controller도 아직 없습니다. 응답 예시 및 상태 코드는 구현 후 검증이 필요합니다.

모든 API는 `/api`로 시작합니다. 단, 구글 로그인(AUTH-01, AUTH-02)은 OAuth 2.0 표준 경로를 사용합니다.

### 6-1. 인증 및 회원 관리 (MEMBERS)

| API ID | 기능 | Method | Endpoint |
| --- | --- | --- | --- |
| AUTH-01 | 구글 소셜 로그인 | GET | `/oauth2/authorization/google` |
| AUTH-02 | 구글 로그인 콜백 | GET | `/login/oauth2/code/google` |
| AUTH-03 | 로그아웃 | POST | `/api/auth/logout` |
| MEMBER-01 | 내 회원 정보 조회 | GET | `/api/members/me` |
| MEMBER-02 | 내 회원 정보 수정 | PATCH | `/api/members/me` |
| MEMBER-03 | 회원 탈퇴 | DELETE | `/api/members/me` |

- `username`, `email`은 구글에서 받아옵니다. `email`은 수정할 수 없습니다.
- 내 정보 수정(MEMBER-02)으로 바꿀 수 있는 값은 `username`, `birthyear`, `gender`입니다.

### 6-2. 도서 관리 (BOOK)

| API ID | 기능 | Method | Endpoint |
| --- | --- | --- | --- |
| BOOK-01 | 전체 도서 조회 | GET | `/api/books` |
| BOOK-02 | 특정 도서 조회 | GET | `/api/books/{bookId}` |
| BOOK-03 | 도서 등록 | POST | `/api/books` |
| BOOK-04 | 도서 수정 | PATCH | `/api/books/{bookId}` |
| BOOK-05 | 도서 삭제 | DELETE | `/api/books/{bookId}` |
| BOOK-06 | 도서 검색 | GET | `/api/books?keyword={keyword}` |
| BOOK-07 | 내가 작성한 도서 조회 | GET | `/api/members/me/books` |
| BOOK-08 | AI 표지 이미지 생성 | POST | `/api/covers/generate` |

**도서(Book) 응답 예시**
```json
{
  "id": 1,
  "title": "별빛 아래의 서점",
  "author": "홍길동",
  "genre": "에세이",
  "content": "바닷가 작은 마을, 밤에만 문을 여는 서점이 있다.",
  "coverImageUrl": "data:image/png;base64,...",
  "createdAt": "2026-12-04T09:00:00",
  "updatedAt": "2026-12-04T09:00:00"
}
```

**입력 규칙 (프론트엔드 검사와 동일)**
- `title`, `author`, `genre`, `content`는 필수입니다.
- `title`은 50자 이하, `content`는 10자 이상이어야 합니다.
- `genre`는 `소설`, `에세이`, `시`, `판타지`, `SF`, `추리/스릴러`, `로맨스`, `자기계발`, `기타` 중 하나입니다.
- `coverImageUrl`에는 AI가 만든 표지가 **base64 data URL**(수 MB)로 저장되므로, 길이 제한이 없는 타입을 써야 합니다.

### 6-3. 찜 관리 (LIKES)

| API ID | 기능 | Method | Endpoint |
| --- | --- | --- | --- |
| LIKE-01 | 도서 찜 등록 | POST | `/api/books/{bookId}/likes` |
| LIKE-02 | 도서 찜 취소 | DELETE | `/api/books/{bookId}/likes` |
| LIKE-03 | 도서 찜 개수 조회 | GET | `/api/books/{bookId}/likes/count` |
| LIKE-04 | 내가 찜한 도서 조회 | GET | `/api/members/me/likes` |
| LIKE-05 | 특정 도서 찜 여부 조회 | GET | `/api/books/{bookId}/likes/me` |

- 같은 회원은 같은 도서를 한 번만 찜할 수 있습니다 (`members_id`, `book_id` 유니크).
- 찜 개수는 별도 필드 없이 LIKES 행 개수로 계산합니다.

### 공통 규칙
- 요청·응답 JSON 필드는 프론트엔드에 맞춰 **camelCase**를 사용합니다 (`coverImageUrl`, `createdAt`, `updatedAt`).
- 수정은 **PATCH**이며, 바뀐 필드만 보냅니다.
- `createdAt`, `updatedAt`은 서버가 자동으로 기록합니다.
- 상태 코드: 조회·수정 `200`, 등록 `201`, 삭제 `204`, 잘못된 입력 `400`, 로그인 필요 `401`, 권한 없음 `403`, 없는 데이터 `404`, 중복 찜 `409`.

---

## 7. 프론트엔드 연동

> 다음 주소 변경은 백엔드 기능이 완성되고 요청·응답을 맞춘 뒤 적용하는 계획입니다.

4차 프론트엔드는 서버 주소를 `src/api/config.js`의 `API_URL` 하나로 관리하고, 그 뒤에 `/books`를 붙여 호출합니다.
백엔드 API가 `/api`로 시작하므로 `API_URL`에 `/api`까지 넣습니다.

```js
// 변경 전 (json-server)
export const API_URL = 'http://localhost:3000';
// 변경 후 (Spring Boot)
export const API_URL = 'http://localhost:8080/api';
```

| 프론트엔드 기능 | 현재 (4차) | 5차 백엔드 |
| --- | --- | --- |
| 목록·상세·등록·수정·삭제 | json-server | BOOK-01 ~ 05 |
| 제목·저자 검색, 장르 필터 | 프론트엔드에서 처리 | BOOK-06 |
| AI 표지 생성 | 프론트엔드가 OpenAI 직접 호출 | BOOK-08 |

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
| ERD · API 정의서 | ✅ 완료 |
| Spring Boot 프로젝트 생성 | ✅ 완료 |
| Entity — Book, Member, Likes | ✅ 완료 |
| Entity — Comment | ⏳ 예정 |
| 도서 API (BOOK-01 ~ 07) | ⏳ 예정 |
| AI 표지 생성 API (BOOK-08) | ⏳ 예정 |
| 구글 로그인 · 회원 API (AUTH, MEMBER) | ⏳ 예정 |
| 찜 API (LIKE-01 ~ 05) | ⏳ 예정 |
| CORS 설정 (WebConfig) | ✅ 완료 (`http://localhost:5173`) |

---

[5차 백엔드 기획 노션](https://app.notion.com/p/5-BackEnd-11-42c6b1d95ada80fdb12cf3049ed64fdc)

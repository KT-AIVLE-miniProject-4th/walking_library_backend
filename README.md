# 📚 책임 — Backend

> KT AIVLE School AI 트랙 5차 미니프로젝트 · **3반 11조**
> ; 당신의 이야기를 책으로, 책임.

**책임**은 누구나 글을 책으로 등록하고 작가가 될 수 있는 창작 플랫폼입니다.
이 저장소는 4차 미니프로젝트에서 만든 React 프론트엔드([walking_library](https://github.com/KT-AIVLE-miniProject-4th/walking_library))의 json-server를
**Spring Boot REST API 서버**로 교체하는 백엔드 프로젝트입니다.

**README 작성: [amugeona0159](https://github.com/amugeona0159), [hongsujin2eeZyo](https://github.com/hongsujin2eeZyo)**

---


## 현재 구현 상태

도서 CRUD 5종, 입력 검증, 구글 로그인, 회원 정보 조회·수정·탈퇴, 좋아요, 인기 도서 정렬이 `main`에 병합되어 동작합니다. 3일차에 사용자 정의 예외, 전역 예외 처리, 트랜잭션을 적용했습니다([11장](#11-미션-56-구현-내용-3일차)). 4일차에 AI 표지 생성·저장 흐름을 완성했습니다([12장](#12-미션-7-구현-내용-4일차)).

| 구분 | 현재 상태 |
| --- | --- |
| 도서 CRUD + 검증 (미션 3·4) | ✅ 완료 |
| 예외 처리 + 트랜잭션 (미션 5·6) | ✅ 완료 |
| 구글 로그인 · 회원 · 좋아요 (팀 추가 기능) | ✅ 완료 |
| CORS | ✅ `http://localhost:5173` |
| AI 표지 생성 (미션 7) | ✅ 완료 |
| 댓글 | ❌ 범위 제외 (12.04 결정) |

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
10. [미션 3·4 구현 내용](#10-미션-34-구현-내용-2일차)
11. [미션 5·6 구현 내용](#11-미션-56-구현-내용-3일차)
12. [미션 7 구현 내용](#12-미션-7-구현-내용-4일차)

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

> 모든 API가 `main`에 구현되어 있습니다. BOOK-08(AI 표지 저장)은 별도 API 없이 BOOK-04(`PATCH /api/books/{bookId}`)로 `coverImageUrl`만 보내 표지를 저장합니다. 로그아웃은 Spring Security 기본 경로인 `POST /logout`을 사용합니다.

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
| BOOK-08 | AI 표지 저장 | PATCH | `/api/books/{bookId}` (body: `coverImageUrl`만) |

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
- `coverImageUrl`에는 AI가 만든 표지가 **base64 data URL**(수 MB)로 저장되므로, 길이 제한이 없는 **TEXT 컬럼**(`@Column(columnDefinition = "TEXT")`)을 사용합니다. 표지 생성은 프론트엔드가 OpenAI를 직접 호출하고, 백엔드는 받은 값을 저장만 합니다.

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
| 2일차 (12.07) | 미션 3·4: 도서 CRUD 5종, 입력 검증, Postman 테스트, 프론트 1차 연동 / 팀 추가 기능: 좋아요, 회원, 구글 로그인 |
| 3일차 (12.08) | 미션 5·6: 사용자 정의 예외(`BookNotFoundException`, `MemberNotFoundException`), 전역 예외 처리(`@RestControllerAdvice`), Service별 `@Transactional` 적용, Postman 예외 시나리오 / 프론트: 에러 메시지 표시, 작성자 버튼 처리, 정렬 토글, 마이페이지 꾸미기 |
| 4일차 (12.09) | 미션 7: AI 표지 생성·저장 흐름 완성 (프론트가 OpenAI 호출 → `coverImageUrl`을 POST/PATCH로 전송 → TEXT 컬럼 저장), 도서 삭제 롤백 실험 코드 제거, README 정리 |

---

## 9. 진행 현황

| 항목 | 상태 |
| --- | --- |
| ERD · API 정의서 | ✅ 완료 |
| Spring Boot 프로젝트 생성 | ✅ 완료 |
| Entity — Book, Members, Likes | ✅ 완료 |
| 도서 API (BOOK-01 ~ 07) | ✅ 완료 |
| 구글 로그인 · 회원 API (AUTH, MEMBER) | ✅ 완료 |
| 찜 API (LIKE-01 ~ 05) | ✅ 완료 |
| 예외 처리 · 트랜잭션 (미션 5·6) | ✅ 완료 |
| CORS 설정 (WebConfig) | ✅ 완료 (`http://localhost:5173`) |
| AI 표지 생성 (BOOK-08) | ✅ 완료 |
| Entity — Comment | ❌ 범위 제외 |

---

## 10. 미션 3·4 구현 내용 (2일차)

> 이 장은 [12.07 회의록](https://app.notion.com/p/12-07-42c6b1d95ada8078a442e5e5e335a4de)의 작업 범위를 기록합니다. 2일차 PR #11·#18로 병합되어 Postman으로 확인했습니다.

### 미션 3. Repository + Service + GET 2종

| 계층 | 담당 내용 | 상태 |
| --- | --- | --- |
| Repository | `JpaRepository<Book, Long>`의 `findAll`, `findById`, `save`, `delete` 활용. H2에서 데이터 확인 | ✅ 구현 완료 |
| Service | `BookService`에서 목록·상세 조회 구현, `@RequiredArgsConstructor`로 의존성 주입 | ✅ 구현 완료 |
| Controller | `GET /api/books`, `GET /api/books/{bookId}` | ✅ 구현 완료 |
| 프론트 연동 | `src/api/config.js`의 `API_URL`을 `http://localhost:8080/api`로 변경 | 별도 프론트엔드 저장소 작업, 이 백엔드 저장소의 변경 사항 아님 |

### 미션 4. POST / PATCH / DELETE + 검증

| 메서드 | URL | 요청 Body | 목표 응답 |
| --- | --- | --- | --- |
| POST | `/api/books` | title, author, genre, content, 선택적 coverImageUrl | `201 Created` + 저장된 도서 |
| PATCH | `/api/books/{bookId}` | 바꿀 필드만 (`BookUpdateRequest`) | `200 OK` + 수정된 도서 |
| DELETE | `/api/books/{bookId}` | 없음 | `204 No Content` |

| 필드 | main에 적용된 Bean Validation 규칙 |
| --- | --- |
| title | 필수(`@NotBlank`), 50자 이하(`@Size(max = 50)`) |
| author | 필수, 50자 이하 |
| genre | 필수. 허용 장르 목록 검사 및 최대 20자 요청 검증은 아직 없음 |
| content | 필수, 10자 이상(`@Size(min = 10)`) |

- `Book` 엔티티에 등록에 필요한 `@NotBlank`와 길이 제한을 선언하고, Controller의 `@RequestBody`에 `@Valid`를 연결해 HTTP 요청 단계에서 400을 냅니다. DB의 `@Column(nullable = false)`는 별도 제약입니다.
- PATCH에는 별도 `BookUpdateRequest`를 사용해야 합니다. 이 DTO의 `@Size`는 `null`을 허용하므로 표지만 보내도 다른 필드가 없어 요청을 받을 수 있습니다. 반면 `Book` 엔티티를 그대로 검증하면 생략한 필드가 `@NotBlank`에 걸리므로 PATCH는 `@Valid BookUpdateRequest`를 받습니다.
- 수정 로직은 DTO에서 `null`이 아닌 필드만 기존 도서에 반영해야 합니다. 회의록의 2일차 계획에서는 수정 후 `save()`를 직접 호출하고, 3일차에 트랜잭션과 예외 처리를 정리합니다. 도서 삭제 시 연결된 찜 정리도 별도로 필요합니다.
- `Book.member`에 `@JsonIgnore`를 적용해 도서 JSON에서 회원 정보를 제외했습니다. 지연 로딩 프록시의 직렬화 문제를 피하는 목적도 있습니다. 작성자 연결은 서버에서 로그인 회원을 기준으로 처리해야 합니다.
- 존재하지 않는 도서의 `404` 처리, 로그인 필요 시 `401` 등 공통 오류 규칙은 3일차([11장](#11-미션-56-구현-내용-3일차))에서 구현했습니다.

### Postman으로 확인할 순서

1. [`docs/postman/bookapp.postman_collection.json`](https://github.com/KT-AIVLE-miniProject-4th/walking_library_backend/blob/main/docs/postman/bookapp.postman_collection.json)을 Postman에서 Import합니다. Book CRUD 10개, Likes 4개, Members 5개로 총 19개 요청입니다.
2. 컬렉션 변수 `baseUrl`(기본 `http://localhost:8080`)과 `bookId`(기본 `1`)를 확인합니다. 개발용 H2 데이터는 서버를 재시작하면 초기화되며 `DataInitializer`가 샘플 회원 1명·도서 3권을 넣습니다.
3. 도서 등록 응답의 `id`를 `bookId`에 입력합니다. 빈 제목 POST·짧은 내용 POST/PATCH는 **400**, 표지만 PATCH는 **200**, GET 도서 응답의 `member` 미포함을 확인합니다.
4. 삭제 요청은 해당 도서를 지우므로 조회·수정 확인이 끝난 뒤 실행합니다. 회원 탈퇴 요청도 개발용 계정에서 마지막에 실행합니다. 도서 등록·수정·삭제와 좋아요·회원 요청에는 로그인 세션 쿠키(`JSESSIONID`)가 필요합니다.

HTTP 상태 코드에서 `200`은 성공, `201`은 생성 성공, `204`는 응답 본문 없는 성공, `400`은 잘못된 입력입니다. 컬렉션의 요청 이름에 붙은 숫자는 기대하는 상태 코드입니다.

---

## 11. 미션 5·6 구현 내용 (3일차)

> 3일차 목표: 백엔드 예외 처리와 트랜잭션 적용. 작업 분배는 [12.08 회의록](https://app.notion.com/p/12-08-42c6b1d95ada800492e7f12956704d94)을 따릅니다. 아래 응답은 Postman `Exceptions` 폴더와 React 화면에서 확인합니다.

### 병합 현황

| 이슈 | 내용 | 담당 | 상태 |
| --- | --- | --- | --- |
| #0 | 공용 예외 클래스 + `GlobalExceptionHandler` + Security 401 JSON | 전용제 | ✅ 병합 (PR #23) |
| #1 | `BookService` 예외 + `@Transactional` | 박주영 | ✅ 병합 (PR #27) |
| #2 | README 미션 5·6 + Postman 예외 폴더 | 홍수진 | ✅ 병합 (PR #21) |
| #3 | `LikesService` 예외 + `@Transactional` | 김건우 | ✅ 병합 (PR #29) |
| #4 | `MembersService` 예외 + `@Transactional`, 회원 수정 `@Valid`, 탈퇴 후 세션 종료 | 신희진 | ✅ 병합 (PR #26) |

### 미션 5. 사용자 정의 예외 + @Transactional

**사용자 정의 예외** (`exception` 패키지, `RuntimeException` 상속)

| 클래스 | 던지는 곳 | 응답 |
| --- | --- | --- |
| `BookNotFoundException` | `BookService.findById` (수정·삭제도 내부에서 호출), `LikesService` | 404 |
| `MemberNotFoundException` | `MembersService.getMe`, `LikesService.like` | 404 |

```java
public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(Long bookId) {
        super("도서를 찾을 수 없습니다. id=" + bookId);
    }
}
```

```java
// BookService: 상세 조회에서 도서가 없으면 예외 발생 → GlobalExceptionHandler가 404로 변환
@Transactional(readOnly = true)
public Book findById(Long id) {
    return bookRepository.findById(id)
            .orElseThrow(() -> new BookNotFoundException(id));
}
```

- Service는 예외를 **던지기만** 하고, 상태 코드와 메시지는 `GlobalExceptionHandler`가 정리합니다.
- `update`·`delete`도 내부에서 `findById`를 호출하므로 없는 도서의 수정·삭제도 자동으로 404가 됩니다.

**트랜잭션 적용** (`org.springframework.transaction.annotation.Transactional`)

| Service | `@Transactional` (등록·수정·삭제) | `@Transactional(readOnly = true)` (조회) |
| --- | --- | --- |
| BookService | create, update, delete | findAll, findById, findByMember |
| LikesService | like, unlike | count, isLiked, myLikes |
| MembersService | updateMe, deleteMe | getMe |

- CUD 메서드는 중간에 예외가 나면 자동 ROLLBACK 됩니다. 예: 회원 탈퇴는 ① 내 좋아요 ② 내 책의 좋아요 ③ 내 책 ④ 회원 순서로 지우는데, 한 단계라도 실패하면 전부 원래대로 돌아갑니다.
- 조회 메서드는 `readOnly = true`로 변경 감지(Dirty Checking)를 꺼서 가볍게 실행합니다.
- `jakarta.transaction.Transactional`에는 `readOnly` 속성이 없어서 Spring 것을 사용합니다.

### 미션 6. 전역 예외 처리 (@RestControllerAdvice)

`GlobalExceptionHandler`가 모든 Controller의 예외를 한 곳에서 받아 같은 모양의 JSON(`ErrorResponse`)으로 응답합니다.

| 예외 | 상황 | 상태 코드 |
| --- | --- | --- |
| `BookNotFoundException`, `MemberNotFoundException` | 도서·회원 없음 | 404 |
| `MethodArgumentNotValidException` | `@Valid` 검증 실패 | 400 + 필드별 메시지 |
| `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException` | JSON 형식 오류, `/api/books/abc` | 400 |
| `ResponseStatusException` | 로그인 필요, 본인 도서가 아님 | 401, 403 |
| `NoResourceFoundException` | 없는 주소 | 404 |
| `HttpRequestMethodNotSupportedException` | 지원하지 않는 메서드 | 405 |
| `Exception` | 그 밖의 오류 (내용은 서버 로그에만) | 500 |

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({BookNotFoundException.class, MemberNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(404, e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(400, "입력값을 확인해 주세요.", errors));
    }
    // ... 400(형식), 401·403, 404(주소), 405, 500 핸들러는 소스 참고
}
```

전체 코드: [`exception/GlobalExceptionHandler.java`](src/main/java/com/aivle/bookapp/exception/GlobalExceptionHandler.java), [`exception/ErrorResponse.java`](src/main/java/com/aivle/bookapp/exception/ErrorResponse.java)

로그인하지 않고 `/api/**`를 호출할 때의 401은 Controller 앞의 Spring Security에서 발생하므로, `SecurityConfig`에서 같은 모양의 JSON을 직접 응답합니다.

**에러 응답 예시** — `errors`는 검증 실패(400)일 때만 포함됩니다.

도서 없음 → 404
```json
{ "status": 404, "message": "도서를 찾을 수 없습니다. id=999", "timestamp": "2026-12-08T10:00:00" }
```

검증 실패 → 400
```json
{
  "status": 400,
  "message": "입력값을 확인해 주세요.",
  "errors": { "title": "제목은 필수입니다.", "content": "내용은 10자 이상 입력해 주세요." },
  "timestamp": "2026-12-08T10:00:00"
}
```

### 예외 시나리오 확인

[`docs/postman/bookapp.postman_collection.json`](docs/postman/bookapp.postman_collection.json)의 **Exceptions** 폴더에 시나리오 15종(요청 18개)을 넣었습니다. 요청마다 Tests 스크립트가 상태 코드와 `message`/`errors`를 자동 확인합니다. 컬렉션 변수 `otherBookId`에는 다른 계정이 등록한 도서 id를 넣습니다.

| # | 요청 | 기대 응답 | 결과 |
| --- | --- | --- | --- |
| 1 | `GET /api/books/999` | 404 "도서를 찾을 수 없습니다. id=999" | ✅ 통과 |
| 2 | `GET /api/books/abc` | 400 "요청 형식이 올바르지 않습니다." | ✅ 통과 |
| 3 | `GET /api/bookz` | 404 "요청한 주소를 찾을 수 없습니다." | ✅ 통과 |
| 4 | `PUT /api/books/1` | 405 | ✅ 통과 |
| 5 | 비로그인 `POST /api/books` | 401 "로그인이 필요합니다." | ✅ 통과 |
| 6 | `POST /api/books` 제목 빈 값 + 내용 4자 | 400 (`errors.title`, `errors.content`) | ✅ 통과 |
| 7 | `POST /api/books` JSON 깨짐 | 400 | ✅ 통과 |
| 8 | `PATCH /api/books/999`, `DELETE /api/books/999` | 404 | ✅ 통과 |
| 9 | 다른 회원의 도서 `PATCH` | 403 "본인이 등록한 도서만 수정·삭제할 수 있습니다." | ✅ 통과 |
| 10 | `PATCH` 내용 1자 | 400 (`errors.content`) | ✅ 통과 |
| 11 | `POST /api/books/999/likes` | 404 | ✅ 통과 |
| 12 | `GET /api/books/999/likes/count`, `/likes/me`, `DELETE .../likes` | 404 | ✅ 통과 |
| 13 | `PATCH /api/members/me` 닉네임 빈 값 + 출생연도 1800 | 400 (`errors.username`, `errors.birthyear`) | ✅ 통과 |
| 14 | `PATCH /api/members/me` 출생연도에 문자 | 400 | ✅ 통과 |
| 15 | 탈퇴 직후 같은 쿠키로 `GET /api/members/me` | 401 (탈퇴 시 세션 종료) | ✅ 통과 |
| 16 | React `/books/999` 직접 입력 | "도서를 불러오지 못했어요: 도서를 찾을 수 없습니다. id=999" | ✅ 통과 |
| 17 | React 로그아웃 상태 | "새 도서 등록" 버튼 숨김, `/books/new`는 로그인 안내 | ✅ 통과 |
| 18 | React 다른 회원의 도서 상세 | 수정·삭제 버튼 숨김 | ✅ 통과 |
| 19 | React 마이페이지 정보 수정·탭 전환 | 저장 후 이름 바로 반영, 탭별 목록 | ✅ 통과 |
| 20 | React 목록 등록순 / 인기순 / 가나다순 | 좋아요 누른 책이 인기순 맨 앞 | ✅ 통과 |

실행 방법: 컬렉션 Import → 브라우저에서 `http://localhost:8080/oauth2/authorization/google` 로그인 → F12 → Application → Cookies의 `JSESSIONID`를 요청 Headers에 `Cookie: JSESSIONID=값`으로 넣기 → Exceptions 폴더 **Run folder**. 15번은 테스트용 계정으로 맨 마지막에 실행합니다.

### React 화면 캡처

#### 16. 없는 도서 주소 직접 입력
![16 도서를 찾을 수 없을 때](docs/images/%2316%5B%EB%8F%84%EC%84%9C%EC%B0%BE%EC%9D%84%EC%88%98%EC%97%86%EC%9D%84%EB%95%8C%5D.png)

#### 17. 로그아웃 상태
![17-1 새 도서 등록 버튼 안 보임](docs/images/%2317-1%5B%EC%83%88%EB%8F%84%EC%84%9C%EB%93%B1%EB%A1%9D%EB%B2%84%ED%8A%BC%EC%95%88%EB%B3%B4%EC%9E%84%5D.png)

![17-2 books/new로 들어갔을 때](docs/images/%2317-2%5Bbooks_new%EB%A1%9C%EB%93%A4%EC%96%B4%EA%B0%94%EC%9D%84%EB%95%8C%5D.png)

#### 18. 다른 회원의 도서
![18-1 수정·삭제 버튼 안 보임](docs/images/%2318-1%5B%EC%88%98%EC%A0%95%EC%82%AD%EC%A0%9C%EB%B2%84%ED%8A%BC%EC%95%88%EB%B3%B4%EC%9E%84%5D.png)

![18-2 edit 주소로 들어갔을 때](docs/images/%2318-2%5B_edit%EC%9C%BC%EB%A1%9C%EB%93%A4%EC%96%B4%EA%B0%94%EC%9D%84%EB%95%8C%5D.png)

#### 19. 마이페이지
![19-1 마이페이지 화면](docs/images/%2319-1%5B%EB%A7%88%EC%9D%B4%ED%8E%98%EC%9D%B4%EC%A7%80%ED%99%94%EB%A9%B4%5D.png)

![19-2 마이페이지 정보 수정](docs/images/%2319-2%5B%EB%A7%88%EC%9D%B4%ED%8E%98%EC%9D%B4%EC%A7%80%EC%A0%95%EB%B3%B4%EC%88%98%EC%A0%95%5D.png)

![19-3 로그아웃 및 탈퇴 버튼 클릭 시](docs/images/%2319-3%5B%EB%A1%9C%EA%B7%B8%EC%95%84%EC%9B%83%EB%B0%8F%ED%83%88%ED%87%B4%EB%B2%84%ED%8A%BC%ED%81%B4%EB%A6%AD%EC%8B%9C%5D.png)

#### 20. 도서 목록 정렬
![20 도서 목록 정렬](docs/images/%2320%5B%EB%8F%84%EC%84%9C%EB%AA%A9%EB%A1%9D%EC%A0%95%EB%A0%AC%5D.png)

### 트러블슈팅

| 문제 | 원인 | 해결 |
| --- | --- | --- |
| `readOnly`를 쓰면 컴파일 에러 | `jakarta.transaction.Transactional` import | `org.springframework.transaction.annotation.Transactional`로 변경 |
| 비로그인 401 응답 본문이 비어 있음 | Security 필터의 401은 `@RestControllerAdvice`가 받지 못함 | `SecurityConfig`의 인증 진입점에서 JSON 작성 |
| 트랜잭션 없이 `deleteByBookId` 호출 시 500 | `No EntityManager with actual transaction available` | 삭제 메서드에 `@Transactional` |
| 없는 도서 조회가 500 | `IllegalArgumentException`은 전역 핸들러의 500(나머지)으로 감 | `BookNotFoundException`으로 교체 → 404 |
| 도서 삭제가 항상 500 | 롤백 실험용 throw가 `BookService.delete()`에 남아 있었음 | 실험 코드 삭제 → 204 |

---

## 12. 미션 7 구현 내용 (4일차)

> 4일차 목표: AI 표지 생성·저장 흐름 완성. 표지 생성은 프론트엔드가 OpenAI를 직접 호출하고, 백엔드는 별도 API 없이 기존 BOOK-03(POST)·BOOK-04(PATCH)로 `coverImageUrl`을 받아 저장합니다.

### AI 표지 흐름

| 단계 | 위치 | 내용 |
| --- | --- | --- |
| ① | React | 사용자가 입력한 API Key와 프롬프트로 OpenAI 이미지 생성 API(`gpt-image-2`) 호출 |
| ② | OpenAI | 생성한 이미지를 `b64_json`(base64 문자열)으로 응답 |
| ③ | React | `data:image/...;base64,...` 형태의 **Data URL**로 변환 → 미리보기, 마음에 들지 않으면 재생성 |
| ④ | React → 백엔드 | 등록은 `POST /api/books`, 수정은 `PATCH /api/books/{bookId}`의 body에 `coverImageUrl` 전송 |
| ⑤ | 백엔드 | `BookService.update`(등록은 `create`)가 `coverImageUrl`을 **TEXT 컬럼**에 저장 |
| ⑥ | React | 목록·상세 화면에서 `<img src={coverImageUrl}>`로 표지 표시 |

- OpenAI **API Key는 백엔드에 저장하지 않습니다.** 서버·파일·DB 어디에도 남기지 않고, 화면에서 입력한 값으로 브라우저가 OpenAI를 직접 호출합니다.
- 이미지는 별도 파일 서버 없이 Data URL 문자열 그대로 도서 행에 저장됩니다.

### 백엔드 코드

```java
// Book.java: base64 Data URL은 수 MB라 VARCHAR(255)로는 부족 → 길이 제한 없는 TEXT
@Column(columnDefinition = "TEXT")
private String coverImageUrl;
```

```java
// BookService.update: PATCH에 coverImageUrl이 들어 있으면 표지만 교체 (null이면 기존 값 유지)
if (request.getCoverImageUrl() != null) book.setCoverImageUrl(request.getCoverImageUrl());
```

### 프론트엔드 코드 요약 ([walking_library](https://github.com/KT-AIVLE-miniProject-4th/walking_library))

```js
// src/api/openai.js: OpenAI 응답의 b64_json → Data URL 변환
const b64 = data?.data?.[0]?.b64_json;
if (!b64) throw new Error('응답 형식이 예상과 달라요');
return `data:image/${outputFormat};base64,${b64}`;
```

```js
// src/pages/BookEditPage.jsx: 바뀐 필드만 모아 PATCH (표지만 바꾸면 coverImageUrl만 전송)
if (coverImageUrl !== (book.coverImageUrl || '')) patch.coverImageUrl = coverImageUrl;
const updatedBook = await updateBook(id, patch);   // PATCH /api/books/{id}
```

- `openai.js`는 401이면 "API Key를 확인해 주세요", 429면 사용량 한도 메시지를 보여 줍니다.

### 확인 결과

| # | 확인 항목 | 기대 결과 | 결과 |
| --- | --- | --- | --- |
| 1 | AI 표지를 넣어 도서 등록 | 201, 목록·상세에 표지 표시 | ✅ 통과 |
| 2 | 수정 화면에서 표지 재생성 후 저장 → 새로고침 | 바뀐 표지가 유지됨 | ✅ 통과 |
| 3 | 약 4MB / 12MB Data URL로 `PATCH` | 둘 다 200 | ✅ 통과 |
| 4 | API Key 미입력 | 생성 버튼 비활성 | ✅ 통과 |
| 5 | 잘못된 API Key 입력 | "API Key를 확인해 주세요" 메시지 | ✅ 통과 |
| 6 | 다른 회원의 도서 표지 `PATCH` | 403 "본인이 등록한 도서만 수정·삭제할 수 있습니다." | ✅ 통과 |
| 7 | 로그아웃 상태에서 `PATCH` | 401 "로그인이 필요합니다." | ✅ 통과 |
| 8 | 본인 도서 삭제 | 204 | ✅ 통과 |

### React 화면 캡처

#### 21. AI 표지 생성 모달
![21 AI 표지 생성 모달](docs/images/%2321%5BAI%ED%91%9C%EC%A7%80%EC%83%9D%EC%84%B1%EB%AA%A8%EB%8B%AC%5D.png)

#### 22. 표지 반영 (목록·상세)
![22-1 표지 반영 목록](docs/images/%2322-1%5B%ED%91%9C%EC%A7%80%EB%B0%98%EC%98%81%EB%AA%A9%EB%A1%9D%5D.png)

![22-2 표지 반영 상세](docs/images/%2322-2%5B%ED%91%9C%EC%A7%80%EB%B0%98%EC%98%81%EC%83%81%EC%84%B8%5D.png)

#### 23. API Key 오류
![23 API Key 오류](docs/images/%2323%5BAPIKey%EC%98%A4%EB%A5%98%5D.png)

#### 24. 도서 삭제
![24 도서 삭제](docs/images/%2324%5B%EB%8F%84%EC%84%9C%EC%82%AD%EC%A0%9C%5D.png)

### 트러블슈팅

| 문제 | 원인 | 해결 |
| --- | --- | --- |
| 표지 저장 시 `Value too long` 위험 | base64 Data URL이 수 MB라 기본 `VARCHAR(255)`를 넘음 | `coverImageUrl`을 `@Column(columnDefinition = "TEXT")`로 선언 |
| 도서 삭제가 항상 500 | 3일차 롤백 실험용 `throw`가 `BookService.delete()`에 남아 있었음 | 실험 코드 삭제 → 204 |

---

[5차 백엔드 기획 노션](https://app.notion.com/p/5-BackEnd-11-42c6b1d95ada80fdb12cf3049ed64fdc)

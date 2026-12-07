package com.aivle.bookapp.security;

/**
 * 지금 로그인한 회원의 id를 꺼내는 공용 도우미.
 * 모든 Service/Controller는 로그인 회원 id가 필요하면 이 클래스만 사용한다.
 *
 * TODO(#6 구글 로그인): SecurityContext에서 실제 회원 id를 꺼내도록 이 파일 안쪽만 교체.
 *  - 지금은 로그인 기능이 없으므로 샘플 회원(id = 1)을 반환한다.
 */
public final class LoginMember {

    private static final Long TEMP_MEMBER_ID = 1L;

    private LoginMember() {
    }

    /** 로그인 안 했으면 null (예: 도서 등록 시 작성자 넣기) */
    public static Long getId() {
        return TEMP_MEMBER_ID;
    }

    /** 로그인 필수 API용. #6 이후에는 로그인 안 했으면 401 */
    public static Long requireId() {
        return TEMP_MEMBER_ID;
    }
}
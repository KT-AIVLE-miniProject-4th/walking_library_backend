package com.aivle.bookapp.exception;

/**
 * 회원이 없을 때 던지는 사용자 정의 예외 (BookNotFoundException과 같은 모양).
 * GlobalExceptionHandler가 404 Not Found 응답으로 바꾼다.
 */
public class MemberNotFoundException extends RuntimeException {

    public MemberNotFoundException(Long memberId) {
        super("회원을 찾을 수 없습니다. id=" + memberId);
    }
}
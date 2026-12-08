package com.aivle.bookapp.exception;

/**
 * [미션 5] 사용자 정의 예외: 도서가 없을 때 던진다.
 * RuntimeException을 상속 → throws 선언 없이 어디서든 던질 수 있다.
 * GlobalExceptionHandler가 이 예외를 404 Not Found 응답으로 바꾼다.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long bookId) {
        super("도서를 찾을 수 없습니다. id=" + bookId);
    }
}
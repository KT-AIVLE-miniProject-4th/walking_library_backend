package com.aivle.bookapp.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 모든 에러 응답의 공통 모양. 예)
 * { "status": 404, "message": "도서를 찾을 수 없습니다. id=999", "timestamp": "..." }
 * { "status": 400, "message": "입력값을 확인해 주세요.", "errors": { "title": "제목은 필수입니다." }, "timestamp": "..." }
 * errors는 검증 실패(400)일 때만 들어가고, 나머지는 JSON에서 빠진다(NON_NULL).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String message,
        Map<String, String> errors,
        LocalDateTime timestamp
) {
    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, null, LocalDateTime.now());
    }

    public static ErrorResponse of(int status, String message, Map<String, String> errors) {
        return new ErrorResponse(status, message, errors, LocalDateTime.now());
    }
}
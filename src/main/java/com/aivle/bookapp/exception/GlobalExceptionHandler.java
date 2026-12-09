package com.aivle.bookapp.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * [미션 6] 전역 예외 처리.
 * 모든 Controller에서 터진 예외가 여기로 모여 ErrorResponse(JSON) 한 가지 모양으로 나간다.
 * Service는 예외를 "던지기만" 하고, 상태 코드·메시지 정리는 이 클래스가 전담한다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ① 404: 도서·회원 없음 (사용자 정의 예외)
    @ExceptionHandler({BookNotFoundException.class, MemberNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(404, e.getMessage()));
    }

    // ② 400: @Valid 검증 실패 → 어떤 필드가 왜 틀렸는지 errors에 담는다
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(400, "입력값을 확인해 주세요.", errors));
    }

    // ③ 400: JSON 모양이 틀림(예: birthyear에 "abc"), 주소의 id가 숫자가 아님(예: /api/books/abc),
    //        필수 쿼리 파라미터 없음(예: /api/members/check-username)
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception e) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(400, "요청 형식이 올바르지 않습니다."));
    }

    // ④ 401·403 등: LoginMember.requireId()(401), BookService 작성자 확인(403)이 던지는 예외
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException e) {
        int status = e.getStatusCode().value();
        String message = e.getReason() != null ? e.getReason() : "요청을 처리할 수 없습니다.";
        return ResponseEntity.status(status).body(ErrorResponse.of(status, message));
    }

    // ⑤ 404: 없는 주소 (예: /api/bookz)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(404, "요청한 주소를 찾을 수 없습니다."));
    }

    // ⑥ 405: 지원하지 않는 메서드 (예: PUT /api/books/1)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ErrorResponse.of(405, "지원하지 않는 요청 방식입니다: " + e.getMethod()));
    }

    // ⑦ 500: 위에서 못 잡은 나머지 전부. 내부 내용은 숨기고 로그에만 남긴다
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        log.error("처리하지 못한 예외", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(500, "서버 오류가 발생했습니다. 잠시 후 다시 시도해 주세요."));
    }
}
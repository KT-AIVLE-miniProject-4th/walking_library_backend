package com.aivle.bookapp.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * BOOK-04 PATCH(부분 수정) 요청.
 * 모든 필드는 null 허용: null이 아닌 필드만 기존 도서에 반영한다.
 * 검증 어노테이션(@Size 등)은 #2(김건우)가 추가.
 */
@Getter
@Setter
@NoArgsConstructor
public class BookUpdateRequest {
    private String title;
    private String author;
    private String genre;
    private String content;
    private String coverImageUrl;
}
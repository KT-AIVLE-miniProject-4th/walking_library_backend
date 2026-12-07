package com.aivle.bookapp.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * BOOK-04 PATCH(부분 수정) 요청.
 * 모든 필드는 null 허용: null이 아닌 필드만 기존 도서에 반영한다.
 * @Size는 null을 허용하므로 표지만 보내는 부분 수정도 가능하다.
 * @NotBlank는 null을 거절하므로 PATCH DTO에 적용하지 않는다.
 */
@Getter
@Setter
@NoArgsConstructor
public class BookUpdateRequest {
    @Size(max = 50, message = "제목은 50자 이하로 입력해 주세요.")
    private String title;

    @Size(max = 50, message = "저자는 50자 이하로 입력해 주세요.")
    private String author;

    private String genre;

    @Size(min = 10, message = "내용은 10자 이상 입력해 주세요.")
    private String content;

    private String coverImageUrl;
}

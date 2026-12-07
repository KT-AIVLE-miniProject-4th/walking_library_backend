package com.aivle.bookapp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MemberUpdateRequest {
    @Size(min = 1, max = 20, message = "닉네임은 1~20자로 입력해 주세요.")
    private String username;

    @Min(value = 1900, message = "출생연도를 확인해 주세요.")
    @Max(value = 2026, message = "출생연도를 확인해 주세요.")
    private Integer birthyear;

    private String gender;
}

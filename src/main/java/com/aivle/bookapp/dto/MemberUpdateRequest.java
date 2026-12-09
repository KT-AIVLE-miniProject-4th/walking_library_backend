package com.aivle.bookapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 내 정보 수정 요청 (PATCH /api/members/me). 보낸 필드만 바꾼다.
 * username(필명) 검사(앞뒤 공백 제거 후 2~20자, 중복 409)는 MembersService에서 한다.
 */
@Getter
@Setter
@NoArgsConstructor
public class MemberUpdateRequest {
    private String username;

    @Min(value = 1900, message = "출생연도를 확인해 주세요.")
    @Max(value = 2026, message = "출생연도를 확인해 주세요.")
    private Integer birthyear;

    private String gender;

    // profileImageUrl은 "안 보냄"(그대로)과 "null 보냄"(사진 삭제)을 구분해야 해서
    // 값이 JSON에 들어 있었는지를 따로 기록한다. (Jackson은 null을 보낸 경우에도 setter를 부른다)
    @Setter(AccessLevel.NONE)
    private String profileImageUrl;

    @JsonIgnore
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private boolean profileImageUrlSent;

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
        this.profileImageUrlSent = true;
    }

    public boolean hasProfileImageUrl() {
        return profileImageUrlSent;
    }
}

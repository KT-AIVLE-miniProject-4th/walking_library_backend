package com.aivle.bookapp.dto;

/**
 * 프로필 만들기 요청 (PUT /api/members/me/profile).
 * - username: 필수, 앞뒤 공백 제거 후 2~20자, 다른 회원과 중복 불가 (검사는 MembersService)
 * - profileImageUrl: null, https://..., data:image/...(30만 자 이하) 중 하나
 */
public record ProfileRequest(String username, String profileImageUrl) {
}

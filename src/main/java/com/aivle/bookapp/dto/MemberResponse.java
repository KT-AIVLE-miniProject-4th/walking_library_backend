package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.Members;

import java.time.LocalDateTime;

/**
 * 내 회원 정보 응답 (GET·PATCH /api/members/me, PUT /api/members/me/profile 공통).
 * provider·providerId 같은 내부 값은 내보내지 않는다.
 */
public record MemberResponse(
        Long id,
        String email,
        String username,
        Integer birthyear,
        String gender,
        LocalDateTime createdAt,
        String profileImageUrl,
        String googleImageUrl,
        boolean profileCompleted
) {
    public static MemberResponse from(Members member) {
        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getUsername(),
                member.getBirthyear(),
                member.getGender(),
                member.getCreatedAt(),
                member.getProfileImageUrl(),
                member.getGoogleImageUrl(),
                member.isProfileCompleted());
    }
}

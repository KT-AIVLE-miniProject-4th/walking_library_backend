package com.aivle.bookapp.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.server.ResponseStatusException;

/**
 * 지금 로그인한 회원의 id를 꺼내는 공용 도우미.
 * 모든 Service/Controller는 로그인 회원 id가 필요하면 이 클래스만 사용한다.
 * (구글 로그인 시 CustomOAuth2UserService가 memberId를 넣어 둔다)
 */
public final class LoginMember {

    public static final String MEMBER_ID_KEY = "memberId";

    private LoginMember() {
    }

    /** 로그인 안 했으면 null (예: 도서 등록 시 작성자 넣기) */
    public static Long getId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof OAuth2User user) {
            Object id = user.getAttribute(MEMBER_ID_KEY);
            if (id instanceof Number number) {
                return number.longValue();
            }
        }
        return null;
    }

    /** 로그인 필수 API용. 로그인 안 했으면 401 */
    public static Long requireId() {
        Long id = getId();
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        return id;
    }
}
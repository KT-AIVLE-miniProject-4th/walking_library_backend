package com.aivle.bookapp.security;

import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.repository.MembersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

/**
 * 구글 로그인 성공 직후 Spring Security가 호출한다.
 * 구글 정보로 MEMBERS를 찾고, 없으면 새로 저장(회원가입)한 뒤
 * 로그인 정보(세션)에 우리 DB의 memberId를 넣어 둔다 → LoginMember가 꺼내 씀.
 */
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final int USERNAME_MAX = 20;

    private final MembersRepository membersRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User googleUser = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId(); // "google"
        String providerId = googleUser.getAttribute("sub");
        String email = googleUser.getAttribute("email");
        String name = googleUser.getAttribute("name");

        Members member = membersRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> {
                    Members newMember = new Members();
                    newMember.setProvider(provider);
                    newMember.setProviderId(providerId);
                    newMember.setEmail(email);
                    newMember.setUsername(toUsername(name, email));
                    return membersRepository.save(newMember);
                });

        Map<String, Object> attributes = new HashMap<>(googleUser.getAttributes());
        attributes.put(LoginMember.MEMBER_ID_KEY, member.getId());
        return new DefaultOAuth2User(googleUser.getAuthorities(), attributes, "sub");
    }

    // 이름이 없으면 이메일 앞부분, 20자(컬럼 길이) 넘으면 자르기
    private String toUsername(String name, String email) {
        String base = (name != null && !name.isBlank()) ? name : email.split("@")[0];
        return base.length() > USERNAME_MAX ? base.substring(0, USERNAME_MAX) : base;
    }
}
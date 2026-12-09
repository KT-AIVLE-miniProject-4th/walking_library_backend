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

    private static final int GOOGLE_IMAGE_MAX = 500; // Members.googleImageUrl 컬럼 길이

    private final MembersRepository membersRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User googleUser = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId(); // "google"
        String providerId = googleUser.getAttribute("sub");
        String email = googleUser.getAttribute("email");
        String picture = googleUser.getAttribute("picture");

        // 처음이면 가입. 필명(username)은 비워 두고 프로필 만들기에서 정한다
        // (구글 이름을 넣으면 다른 회원과 겹칠 때 unique 제약으로 가입이 실패하므로)
        Members member = membersRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> {
                    Members newMember = new Members();
                    newMember.setProvider(provider);
                    newMember.setProviderId(providerId);
                    newMember.setEmail(email);
                    return newMember;
                });

        // 구글 사진은 로그인할 때마다 최신 값으로 갱신 (너무 긴 주소는 저장하지 않음)
        member.setGoogleImageUrl(picture != null && picture.length() <= GOOGLE_IMAGE_MAX ? picture : null);
        member = membersRepository.save(member);

        Map<String, Object> attributes = new HashMap<>(googleUser.getAttributes());
        attributes.put(LoginMember.MEMBER_ID_KEY, member.getId());
        return new DefaultOAuth2User(googleUser.getAuthorities(), attributes, "sub");
    }
}
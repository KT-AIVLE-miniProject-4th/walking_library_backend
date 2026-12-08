package com.aivle.bookapp.config;

import com.aivle.bookapp.security.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * 구글 로그인(Spring Security OAuth2 기본 흐름, 세션 방식) 설정.
 *  - 로그인 시작: GET /oauth2/authorization/google
 *  - 로그인 성공: React(<http://localhost:5173>)로 이동
 *  - 로그아웃: POST /logout → 200
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String FRONT_URL = "http://localhost:5173";

    private final CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // WebConfig의 corsConfigurationSource Bean(5173, credentials 허용)을 사용
                // → 로그아웃·401 같은 Security 응답에도 CORS 헤더가 붙음
                .cors(Customizer.withDefaults())
                // REST API + 개발 단계라 CSRF 비활성화 (안 끄면 POST/PATCH/DELETE가 403)
                .csrf(csrf -> csrf.disable())
                // H2 콘솔은 iframe을 써서 같은 출처 허용
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/h2-console/**", "/oauth2/**", "/login/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/books/*/likes/count").permitAll()
                        .requestMatchers("/api/members/**").authenticated()
                        .requestMatchers("/api/books/*/likes", "/api/books/*/likes/**").authenticated()
                        // ★ 도서 조회는 누구나
                        .requestMatchers(HttpMethod.GET, "/api/books", "/api/books/**").permitAll()
                        // ★ 도서 등록·수정·삭제는 로그인 필요
                        .requestMatchers(HttpMethod.POST, "/api/books").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/books/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/books/**").authenticated()
                        .anyRequest().permitAll()
                )

                // /api/** 를 로그인 없이 부르면 구글 로그인 페이지로 보내지 말고 401 JSON 응답
                // ★ 3일차: 빈 401 대신 ErrorResponse와 같은 모양의 JSON 본문을 보낸다
                //   (이 401은 Controller에 오기 전 Security 필터에서 나므로 GlobalExceptionHandler가 못 잡음)
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        (request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"status\":401,\"message\":\"로그인이 필요합니다.\"}");
                        },
                        PathPatternRequestMatcher.withDefaults().matcher("/api/**")))

                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .defaultSuccessUrl(FRONT_URL, true))

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpStatus.OK.value()))
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"));

        return http.build();
    }
}
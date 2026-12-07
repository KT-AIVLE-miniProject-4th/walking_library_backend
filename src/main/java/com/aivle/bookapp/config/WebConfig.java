package com.aivle.bookapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS 설정 (React http://localhost:5173, 쿠키 포함 요청 허용).
 * Spring Security의 CorsFilter가 이 Bean을 사용하므로
 * 컨트롤러 응답뿐 아니라 Security가 직접 만드는 응답(로그아웃 200, 401 등)에도 CORS 헤더가 붙는다.
 * (WebMvcConfigurer.addCorsMappings만 쓰면 이 응답들에 헤더가 빠져 브라우저에서 "Failed to fetch")
 */
@Configuration
public class WebConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

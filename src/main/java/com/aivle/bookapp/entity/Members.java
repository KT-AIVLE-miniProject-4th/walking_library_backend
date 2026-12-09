package com.aivle.bookapp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "members",
        uniqueConstraints = @UniqueConstraint(columnNames = {"provider", "provider_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Members {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 필명. 회원 전체에서 중복 불가. 처음 가입할 때는 null(구글 이름이 겹쳐 가입이 실패하지 않도록)이고
    // 프로필 만들기(PUT /api/members/me/profile)에서 채운다.
    @Column(unique = true, length = 20)
    private String username;

    @Column(nullable = false, updatable = false)
    private String email;

    @Column(name = "provider_id", nullable = false)
    private String providerId;

    @Column(nullable = false)
    private String provider;

    private Integer birthyear;

    @Column(length = 10)
    private String gender;

    // 프로필 사진: 구글 사진 주소(https://...) 또는 프론트가 줄여 보낸 data URL(data:image/jpeg;base64,...).
    // null이면 프론트가 필명 첫 글자 아바타를 보여 준다. 최대 30만 자라 길이 제한 없는 LOB(H2: CLOB, MySQL: LONGTEXT).
    @Lob
    private String profileImageUrl;

    // 구글 OAuth의 picture 속성. 로그인할 때마다 최신 값으로 갱신 (프론트의 "구글 사진 쓰기" 선택지)
    @Column(length = 500)
    private String googleImageUrl;

    // 프로필 만들기를 마쳤는지. 새 회원·기존 회원 모두 false로 시작
    @ColumnDefault("false")
    @Column(nullable = false)
    private boolean profileCompleted = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
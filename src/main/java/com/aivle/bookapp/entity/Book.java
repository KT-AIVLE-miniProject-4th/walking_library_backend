package com.aivle.bookapp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 작성자 정보는 지연 로딩 프록시와 개인정보 노출을 피하려고 응답 JSON에서 제외한다.
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "members_id")
    private Members member;

    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 50, message = "제목은 50자 이하로 입력해 주세요.")
    @Column(nullable = false, length = 50)
    private String title;

    @NotBlank(message = "저자는 필수입니다.")
    @Size(max = 50, message = "저자는 50자 이하로 입력해 주세요.")
    @Column(nullable = false, length = 50)
    private String author;

    @NotBlank(message = "장르는 필수입니다.")
    @Column(nullable = false, length = 20)
    private String genre;

    @NotBlank(message = "내용은 필수입니다.")
    @Size(min = 10, message = "내용은 10자 이상 입력해 주세요.")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String coverImageUrl;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

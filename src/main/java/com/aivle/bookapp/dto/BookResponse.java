package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Members;

import java.time.LocalDateTime;

/**
 * 도서 응답. Book 엔티티를 그대로 내보내면 작성자의 email·providerId까지 노출되므로
 * 작성자는 공개해도 되는 값(id, 필명, 프로필 사진)만 담는다.
 * author는 작성자의 "현재" 필명 → 필명을 바꾸면 예전 책의 저자도 함께 바뀐다.
 * 작성자가 없는 옛 도서는 저장된 author 그대로.
 */
public record BookResponse(
        Long id,
        MemberSummary member,
        String title,
        String author,
        String genre,
        String content,
        String coverImageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record MemberSummary(Long id, String username, String profileImageUrl) {
        static MemberSummary from(Members member) {
            return member == null ? null
                    : new MemberSummary(member.getId(), member.getUsername(), member.getProfileImageUrl());
        }
    }

    public static BookResponse from(Book book) {
        Members member = book.getMember();
        String author = (member != null && member.getUsername() != null) ? member.getUsername() : book.getAuthor();
        return new BookResponse(
                book.getId(),
                MemberSummary.from(member),
                book.getTitle(),
                author,
                book.getGenre(),
                book.getContent(),
                book.getCoverImageUrl(),
                book.getCreatedAt(),
                book.getUpdatedAt());
    }
}

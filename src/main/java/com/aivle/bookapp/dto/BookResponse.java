package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Members;

import java.time.LocalDateTime;

/**
 * 도서 응답. Book 엔티티를 그대로 내보내면 작성자의 email·providerId까지 노출되므로
 * 작성자는 id와 username만 담는다. JSON 모양(member.id, member.username)은 그대로 유지.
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
    public record MemberSummary(Long id, String username) {
        static MemberSummary from(Members member) {
            return member == null ? null : new MemberSummary(member.getId(), member.getUsername());
        }
    }

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                MemberSummary.from(book.getMember()),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getContent(),
                book.getCoverImageUrl(),
                book.getCreatedAt(),
                book.getUpdatedAt());
    }
}

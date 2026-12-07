package com.aivle.bookapp.repository;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Likes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface LikesRepository extends JpaRepository<Likes, Long> {

    // LIKE-03: 도서의 좋아요 개수
    long countByBookId(Long bookId);

    // LIKE-05: 내가 이 도서에 좋아요 했는지
    boolean existsByMemberIdAndBookId(Long memberId, Long bookId);

    // LIKE-02: 좋아요 취소할 때 찾기
    Optional<Likes> findByMemberIdAndBookId(Long memberId, Long bookId);

    // BOOK-05: 도서 삭제 전에 그 도서의 좋아요 먼저 삭제 (호출하는 Service 메서드에 @Transactional 필요)
    void deleteByBookId(Long bookId);

    // MEMBER-03: 탈퇴 전에 그 회원의 좋아요 먼저 삭제 (호출하는 Service 메서드에 @Transactional 필요)
    void deleteByMemberId(Long memberId);

    // MEMBER-03 탈퇴: 내 책에 다른 사람이 누른 좋아요 삭제
    void deleteByBookMemberId(Long memberId);

    // LIKE-04: 내가 좋아요한 도서 목록 (최근에 누른 순)
    @Query("select l.book from Likes l where l.member.id = :memberId order by l.id desc")
    List<Book> findLikedBooks(@Param("memberId") Long memberId);
}
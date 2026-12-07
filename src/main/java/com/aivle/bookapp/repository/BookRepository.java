package com.aivle.bookapp.repository;

import com.aivle.bookapp.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // BOOK-07: 내가 등록한 도서 (최신순)
    List<Book> findByMemberIdOrderByCreatedAtDesc(Long memberId);

    // BOOK-01 sort=likes: 좋아요 많은 순 (같으면 최신순)
    @Query("select b from Book b order by (select count(l) from Likes l where l.book = b) desc, b.createdAt desc")
    List<Book> findAllOrderByLikes();

    // MEMBER-03 탈퇴: 탈퇴한 회원이 쓴 책의 작성자를 비움 (호출하는 Service 메서드에 @Transactional 필요)
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Book b set b.member = null where b.member.id = :memberId")
    int clearMember(@Param("memberId") Long memberId);
}
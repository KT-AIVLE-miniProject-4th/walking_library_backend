package com.aivle.bookapp.repository;

import com.aivle.bookapp.entity.Likes;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikesRepository extends JpaRepository<Likes, Long> {
    long countByBookId(Long bookId);
    boolean existsByMemberIdAndBookId(Long memberId, Long bookId);
}
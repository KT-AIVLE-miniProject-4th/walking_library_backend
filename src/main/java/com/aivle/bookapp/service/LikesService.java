package com.aivle.bookapp.service;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Likes;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.exception.BookNotFoundException;
import com.aivle.bookapp.exception.MemberNotFoundException;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.LikesRepository;
import com.aivle.bookapp.repository.MembersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LikesService {

    private final LikesRepository likesRepository;
    private final MembersRepository membersRepository;
    private final BookRepository bookRepository;

    // 좋아요 누르기
    // 회원·도서가 없으면 404 (이미 눌렀으면 그대로 둔다)
    @Transactional
    public void like(Long memberId, Long bookId) {
        Members member = membersRepository
                .findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        Book book = bookRepository
                .findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        if (likesRepository.existsByMemberIdAndBookId(memberId, bookId)) {
            return;
        }
        likesRepository.save(new Likes(null, member, book));
    }

    // 좋아요 취소
    @Transactional
    public void unlike(Long memberId, Long bookId) {
        checkBookExists(bookId);
        likesRepository.findByMemberIdAndBookId(memberId, bookId).ifPresent(likesRepository::delete);
    }

    // 이 책의 좋아요가 몇 개인지
    @Transactional(readOnly = true)
    public long count(Long bookId) {
        checkBookExists(bookId);
        return likesRepository.countByBookId(bookId);
    }

    // 내가 이 도서에 좋아요 눌렀는지
    @Transactional(readOnly = true)
    public boolean isLiked(Long memberId, Long bookId) {
        checkBookExists(bookId);
        return likesRepository.existsByMemberIdAndBookId(memberId, bookId);
    }

    // 내가 좋아요한 도서 목록 : api/members/me/likes -> MembersController
    @Transactional(readOnly = true)
    public List<Book> myLikes(Long memberId) {
        return likesRepository.findLikedBooks(memberId);
    }

    // 도서가 없으면 BookNotFoundException → GlobalExceptionHandler가 404 JSON으로 응답
    private void checkBookExists(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new BookNotFoundException(bookId);
        }
    }

}
package com.aivle.bookapp.service;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Likes;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.LikesRepository;
import com.aivle.bookapp.repository.MembersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LikesService {

    private final LikesRepository likesRepository;
    private final MembersRepository membersRepository;
    private final BookRepository bookRepository;

    // 좋아요 누르기
    public void like(Long memberId, Long bookId) {
        if(likesRepository.existsByMemberIdAndBookId(memberId, bookId)){
            return;
        }
        Members member = membersRepository
                .findById(memberId)
                .orElseThrow(()-> new IllegalArgumentException("회원을 찾을 수 없습니다. id=" + memberId));
        Book book = bookRepository
                .findById(bookId)
                .orElseThrow(()-> new IllegalArgumentException("도서를 찾을 수 없습니다. id="+ bookId));
        likesRepository.save(new Likes(null, member, book));
    }

    // 좋아요 취소
    public void unlike(Long memberId, Long bookId) {
        likesRepository.findByMemberIdAndBookId(memberId, bookId).ifPresent(likesRepository::delete);
    }

    // 이 책의 좋아요가 몇 개인지
    public long count(Long bookId) {
        return likesRepository.countByBookId(bookId);
    }

    // 내가 이 도서에 좋아요 눌렀는지
    public boolean isLiked(Long memberId, Long bookId) {
        return likesRepository.existsByMemberIdAndBookId(memberId, bookId);
    }

    // 내가 좋아요한 도서 목록 : api/members/me/likes -> MembersController
    public List<Book> myLikes(Long memberId) {
        return likesRepository.findLikedBooks(memberId);
    }

}
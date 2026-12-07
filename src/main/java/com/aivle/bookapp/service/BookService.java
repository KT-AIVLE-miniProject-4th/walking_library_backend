package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.LikesRepository;
import com.aivle.bookapp.repository.MembersRepository;
import com.aivle.bookapp.security.LoginMember;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final LikesRepository likesRepository;
    private final MembersRepository membersRepository;

    public List<Book> findAll(String keyword, String sort) {
        if ("likes".equals(sort)) {
            return bookRepository.findAllOrderByLikes();
        }
        return bookRepository.findAll();
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("도서를 찾을 수 없습니다. id=" + id));
    }

    public Book create(Book book) {
        book.setId(null);

        Long memberId = LoginMember.getId();

        if (memberId != null) {
            membersRepository.findById(memberId)
                    .ifPresent(book::setMember);
        }

        return bookRepository.save(book);
    }

    public Book update(Long id, BookUpdateRequest request) {
        Book book = findById(id);
        checkOwner(book);
        if (request.getTitle() != null) book.setTitle(request.getTitle());
        if (request.getAuthor() != null) book.setAuthor(request.getAuthor());
        if (request.getGenre() != null) book.setGenre(request.getGenre());
        if (request.getContent() != null) book.setContent(request.getContent());
        if (request.getCoverImageUrl() != null) book.setCoverImageUrl(request.getCoverImageUrl());
        return bookRepository.save(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = findById(id);
        checkOwner(book);
        likesRepository.deleteByBookId(id);
        bookRepository.delete(book);
    }

    // 작성자 본인만 수정·삭제 가능 → 아니면 403. 작성자가 없는 도서(샘플 데이터)는 로그인한 누구나 가능
    private void checkOwner(Book book) {
        Long memberId = LoginMember.requireId();
        if (book.getMember() != null && !memberId.equals(book.getMember().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인이 등록한 도서만 수정·삭제할 수 있습니다.");
        }
    }

    public List<Book> findByMember(Long memberId) {
        return bookRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }
}
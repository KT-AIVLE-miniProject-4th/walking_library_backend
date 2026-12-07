package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.LikesRepository;
import com.aivle.bookapp.repository.MembersRepository;
import com.aivle.bookapp.security.LoginMember;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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
        likesRepository.deleteByBookId(id);
        bookRepository.delete(book);
    }

    public List<Book> findByMember(Long memberId) {
        return bookRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }
}
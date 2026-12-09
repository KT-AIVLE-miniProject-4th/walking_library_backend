package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.exception.BookNotFoundException;                 // ★ 추가
import com.aivle.bookapp.exception.MemberNotFoundException;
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

    @Transactional(readOnly = true)
    public List<Book> findAll(String keyword, String sort) {
        if ("likes".equals(sort)) {
            return bookRepository.findAllOrderByLikes();
        }
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));          // IllegalArgumentException(500) → 404
    }

    // 요청의 author는 무시하고, 로그인한 회원을 작성자(member)로 연결한다.
    // author 칼럼에는 등록 시점의 필명을 넣어 두고, 응답에서는 회원의 현재 필명을 보여 준다(BookResponse).
    @Transactional
    public Book create(Book book) {
        book.setId(null);

        Long memberId = LoginMember.requireId();
        Members member = membersRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        if (member.getUsername() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "프로필 만들기에서 필명을 먼저 정해 주세요.");
        }

        book.setMember(member);
        book.setAuthor(member.getUsername());
        return bookRepository.save(book);
    }

    @Transactional
    public Book update(Long id, BookUpdateRequest request) {
        Book book = findById(id);                                            // 없으면 여기서 404
        checkOwner(book);
        if (request.getTitle() != null) book.setTitle(request.getTitle());
        if (request.getGenre() != null) book.setGenre(request.getGenre());
        if (request.getContent() != null) book.setContent(request.getContent());
        if (request.getCoverImageUrl() != null) book.setCoverImageUrl(request.getCoverImageUrl());
        return bookRepository.save(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = findById(id);                                            // 없으면 여기서 404
        checkOwner(book);
        likesRepository.deleteByBookId(id);
        bookRepository.delete(book);
    }

    // 작성자 본인만 수정·삭제 가능 → 아니면 403.
    // 작성자가 없는 도서(샘플 데이터)는 로그인한 누구나 가능
    // 403 ResponseStatusException은 GlobalExceptionHandler가 JSON으로 정리해 줌 → 그대로 둠
    private void checkOwner(Book book) {
        Long memberId = LoginMember.requireId();
        if (book.getMember() != null && !memberId.equals(book.getMember().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인이 등록한 도서만 수정·삭제할 수 있습니다.");
        }
    }

    @Transactional(readOnly = true)
    public List<Book> findByMember(Long memberId) {
        return bookRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }
}
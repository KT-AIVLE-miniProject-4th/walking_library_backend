package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.MemberUpdateRequest;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.security.LoginMember;
import com.aivle.bookapp.service.BookService;
import com.aivle.bookapp.service.LikesService;
import com.aivle.bookapp.service.MembersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/members/me")
@RequiredArgsConstructor
public class MembersController {

    private final MembersService membersService;
    private final BookService bookService;
    private final LikesService likesService;

    @GetMapping
    public ResponseEntity<Members> getMe() {
        Long memberId = LoginMember.requireId();

        Members member = membersService.getMe(memberId);

        return ResponseEntity.ok(member);
    }

    @PatchMapping
    public ResponseEntity<Members> updateMe(@Valid @RequestBody MemberUpdateRequest request) {
        Long memberId = LoginMember.requireId();

        Members member = membersService.updateMe(memberId, request);

        return ResponseEntity.ok(member);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteMe(HttpServletRequest request) {
        Long memberId = LoginMember.requireId();
        membersService.deleteMe(memberId);

        // 기존 로그인 세션 조회 및 무효화
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        // 현재 요청의 인증정보 제거
        SecurityContextHolder.clearContext();

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/books")
    public List<BookResponse> myBooks() {
        Long memberId = LoginMember.requireId();

        return bookService.findByMember(memberId).stream().map(BookResponse::from).toList();
    }

    @GetMapping("/likes")
    public List<BookResponse> myLikes() {
        Long memberId = LoginMember.requireId();

        return likesService.myLikes(memberId).stream().map(BookResponse::from).toList();
    }
}
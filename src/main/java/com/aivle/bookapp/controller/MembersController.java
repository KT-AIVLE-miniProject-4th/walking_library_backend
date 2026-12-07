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
    public ResponseEntity<Members> updateMe(@RequestBody MemberUpdateRequest request) {
        Long memberId = LoginMember.requireId();

        Members member = membersService.updateMe(memberId, request);

        return ResponseEntity.ok(member);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteMe() {
        Long memberId = LoginMember.requireId();
        membersService.deleteMe(memberId);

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
package com.aivle.bookapp.controller;

import com.aivle.bookapp.security.LoginMember;
import com.aivle.bookapp.service.LikesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books/{bookId}/likes")
@RequiredArgsConstructor
public class LikesController {

    private final LikesService likesService;

    //POST 좋아요 201
    @PostMapping
    public ResponseEntity<Void> like(@PathVariable Long bookId) {
        likesService.like(LoginMember.requireId(), bookId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    //DELETE 좋아요 취소 204
    @DeleteMapping
    public ResponseEntity<Void> unlike(@PathVariable Long bookId) {
        likesService.unlike(LoginMember.requireId(),bookId);
        return ResponseEntity.noContent().build();
    }

    //GET 좋아요 개수 : 로그인 없이 가능
    @GetMapping("/count")
    public long count(@PathVariable Long bookId) {
        return likesService.count(bookId);
    }

    // GET 내가 눌렀는지
    @GetMapping("/me")
    public boolean isLiked(@PathVariable Long bookId) {
        return likesService.isLiked(LoginMember.requireId(), bookId);
    }
}
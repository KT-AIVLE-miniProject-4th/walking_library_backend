package com.aivle.bookapp.controller;

import com.aivle.bookapp.service.LikesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books/{bookId}/likes")
@RequiredArgsConstructor
public class LikesController {

    private final LikesService likesService;

    @PostMapping                      // LIKE-01
    public void like(@PathVariable Long bookId) { likesService.like(null, bookId); }

    @DeleteMapping                    // LIKE-02
    public void unlike(@PathVariable Long bookId) { likesService.unlike(null, bookId); }

    @GetMapping("/count")             // LIKE-03
    public long count(@PathVariable Long bookId) { return likesService.count(bookId); }

    @GetMapping("/me")                // LIKE-05
    public boolean isLiked(@PathVariable Long bookId) { return likesService.isLiked(null, bookId); }
}
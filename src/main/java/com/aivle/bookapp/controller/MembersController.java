package com.aivle.bookapp.controller;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.service.BookService;
import com.aivle.bookapp.service.LikesService;
import com.aivle.bookapp.service.MembersService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/members/me")
@RequiredArgsConstructor
public class MembersController {

    private final MembersService membersService;
    private final BookService bookService;
    private final LikesService likesService;

    @GetMapping                       // MEMBER-01
    public Members getMe() { return membersService.getMe(null); }

    @PatchMapping                     // MEMBER-02
    public Members updateMe(@RequestBody Members request) { return membersService.updateMe(null, request); }

    @DeleteMapping                    // MEMBER-03
    public void deleteMe() { membersService.deleteMe(null); }

    @GetMapping("/books")             // BOOK-07
    public List<Book> myBooks() { return bookService.findByMember(null); }

    @GetMapping("/likes")             // LIKE-04
    public List<Book> myLikes() { return likesService.myLikes(null); }
}
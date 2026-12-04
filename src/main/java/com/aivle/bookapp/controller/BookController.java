package com.aivle.bookapp.controller;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping                               // BOOK-01 (+ BOOK-06 keyword, sort=likes)
    public List<Book> getBooks(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String sort) {
        return bookService.findAll(keyword, sort);
    }

    @GetMapping("/{bookId}")                  // BOOK-02
    public Book getBook(@PathVariable Long bookId) {
        return bookService.findById(bookId);
    }

    @PostMapping                              // BOOK-03
    public Book createBook(@RequestBody Book book) {
        return bookService.create(book);
    }

    @PatchMapping("/{bookId}")                // BOOK-04
    public Book updateBook(@PathVariable Long bookId, @RequestBody Book book) {
        return bookService.update(bookId, book);
    }

    @DeleteMapping("/{bookId}")               // BOOK-05
    public void deleteBook(@PathVariable Long bookId) {
        bookService.delete(bookId);
    }
}
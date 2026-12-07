package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @PostMapping
    public ResponseEntity<Book> createBook(
            @Valid @RequestBody Book book) {
        Book saved = bookService.create(book);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(saved);
    }

    @PatchMapping("/{bookId}")
    public Book updateBook(@PathVariable Long bookId,
                           @Valid @RequestBody BookUpdateRequest request) {
        return bookService.update(bookId, request);
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long bookId) {
        bookService.delete(bookId);
        return ResponseEntity.noContent().build();
    }
}
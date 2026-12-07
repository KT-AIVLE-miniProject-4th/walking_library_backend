package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.BookResponse;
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
    public List<BookResponse> getBooks(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String sort) {
        return bookService.findAll(keyword, sort).stream().map(BookResponse::from).toList();
    }

    @GetMapping("/{bookId}")                  // BOOK-02
    public BookResponse getBook(@PathVariable Long bookId) {
        return BookResponse.from(bookService.findById(bookId));
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody Book book) {
        Book saved = bookService.create(book);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BookResponse.from(saved));
    }

    @PatchMapping("/{bookId}")
    public BookResponse updateBook(@PathVariable Long bookId,
                                   @Valid @RequestBody BookUpdateRequest request) {
        return BookResponse.from(bookService.update(bookId, request));
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long bookId) {
        bookService.delete(bookId);
        return ResponseEntity.noContent().build();
    }
}
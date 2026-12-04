package com.aivle.bookapp.service;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public List<Book> findAll(String keyword, String sort) { return null; }

    public Book findById(Long id) { return null; }

    public Book create(Book book) { return null; }

    public Book update(Long id, Book book) { return null; }

    public void delete(Long id) { }

    public List<Book> findByMember(Long memberId) { return null; }
}
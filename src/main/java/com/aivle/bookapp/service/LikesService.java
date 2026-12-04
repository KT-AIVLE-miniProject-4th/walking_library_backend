package com.aivle.bookapp.service;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.repository.LikesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LikesService {

    private final LikesRepository likesRepository;

    public void like(Long memberId, Long bookId) { }

    public void unlike(Long memberId, Long bookId) { }

    public long count(Long bookId) { return 0; }

    public List<Book> myLikes(Long memberId) { return null; }

    public boolean isLiked(Long memberId, Long bookId) { return false; }
}
package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.MemberUpdateRequest;
import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.LikesRepository;
import com.aivle.bookapp.repository.MembersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MembersService {

    private final MembersRepository membersRepository;
    private final LikesRepository likesRepository;
    private final BookRepository bookRepository;

    // 3일차에 exception(404) 추가
    public Members getMe(Long memberId) {
        return membersRepository.findById(memberId)
                .orElseThrow(() ->
                        new IllegalArgumentException("회원을 찾을 수 없습니다. id = " + memberId));
    }

    @Transactional
    public Members updateMe(Long memberId, MemberUpdateRequest request) {
        Members member = getMe(memberId);

        if (request.getUsername() != null)
            member.setUsername(request.getUsername());

        if (request.getBirthyear() != null)
            member.setBirthyear(request.getBirthyear());

        if (request.getGender() != null)
            member.setGender(request.getGender());

        return membersRepository.save(member);
    }

    // 탈퇴 시 작성된 책과 좋아요 모두 삭제
    @Transactional
    public void deleteMe(Long memberId) {
        Members member = getMe(memberId);
        likesRepository.deleteByMemberId(memberId);

        // 탈퇴 회원이 작성한 도서 조회
        List<Book> books = bookRepository.findByMemberIdOrderByCreatedAtDesc(memberId);

        // 탈퇴한 회원이 작성한 책의 좋아요 삭제 => deleteByBookMemberId 가 있으면 좋을 것 같음.
        for (Book book : books) {
            likesRepository.deleteByBookId(book.getId());
        }
        // 탈퇴한 회원이 작성한 책 삭제
        bookRepository.deleteAll(books);

        membersRepository.delete(member);
    }
}
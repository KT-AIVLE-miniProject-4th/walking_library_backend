package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.MemberUpdateRequest;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.LikesRepository;
import com.aivle.bookapp.repository.MembersRepository;
import org.springframework.transaction.annotation.Transactional;
import com.aivle.bookapp.exception.MemberNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MembersService {

    private final MembersRepository membersRepository;
    private final LikesRepository likesRepository;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public Members getMe(Long memberId) {
        return membersRepository.findById(memberId)
                .orElseThrow(() ->
                        new MemberNotFoundException(memberId));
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
        // 탈퇴 회원이 작성한 책의 좋아요 삭제
        likesRepository.deleteByBookMemberId(memberId);
        // 탈퇴 회원이 작성한 도서 삭제
        bookRepository.deleteByMemberId(memberId);

        membersRepository.delete(member);
    }
}
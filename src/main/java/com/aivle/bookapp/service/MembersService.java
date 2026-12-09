package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.MemberUpdateRequest;
import com.aivle.bookapp.dto.ProfileRequest;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.LikesRepository;
import com.aivle.bookapp.repository.MembersRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.aivle.bookapp.exception.MemberNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MembersService {

    private static final int USERNAME_MIN = 2;
    private static final int USERNAME_MAX = 20;
    private static final int PROFILE_IMAGE_MAX = 300_000;
    private static final String DUPLICATE_USERNAME = "이미 사용 중인 필명입니다.";

    private final MembersRepository membersRepository;
    private final LikesRepository likesRepository;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public Members getMe(Long memberId) {
        return membersRepository.findById(memberId)
                .orElseThrow(() ->
                        new MemberNotFoundException(memberId));
    }

    // 필명 사용 가능 여부. 형식이 틀리면 400, 내 현재 필명은 사용 가능
    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(Long memberId, String rawUsername) {
        String username = normalizeUsername(rawUsername);
        return !membersRepository.existsByUsernameAndIdNot(username, memberId);
    }

    // 프로필 만들기: 필명(필수) + 프로필 사진 저장, profileCompleted = true
    @Transactional
    public Members completeProfile(Long memberId, ProfileRequest request) {
        Members member = getMe(memberId);
        String username = normalizeUsername(request.username());
        validateProfileImageUrl(request.profileImageUrl());
        checkDuplicate(memberId, username);

        member.setUsername(username);
        member.setProfileImageUrl(request.profileImageUrl());
        member.setProfileCompleted(true);
        return saveMember(member);
    }

    @Transactional
    public Members updateMe(Long memberId, MemberUpdateRequest request) {
        Members member = getMe(memberId);

        if (request.getUsername() != null) {
            String username = normalizeUsername(request.getUsername());
            checkDuplicate(memberId, username);
            member.setUsername(username);
        }

        if (request.getBirthyear() != null)
            member.setBirthyear(request.getBirthyear());

        if (request.getGender() != null)
            member.setGender(request.getGender());

        // 보낸 경우에만 반영. null을 보내면 사진 삭제(첫 글자 아바타)
        if (request.hasProfileImageUrl()) {
            validateProfileImageUrl(request.getProfileImageUrl());
            member.setProfileImageUrl(request.getProfileImageUrl());
        }

        return saveMember(member);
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

    // 앞뒤 공백 제거 후 2~20자인지 확인 → 아니면 400
    private String normalizeUsername(String rawUsername) {
        String username = rawUsername == null ? "" : rawUsername.strip();
        if (username.length() < USERNAME_MIN || username.length() > USERNAME_MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "필명은 2~20자로 입력해 주세요.");
        }
        return username;
    }

    // null, https://..., data:image/...(30만 자 이하)만 허용 → 아니면 400
    private void validateProfileImageUrl(String url) {
        if (url == null || url.startsWith("https://")) {
            return;
        }
        if (url.startsWith("data:image/") && url.length() <= PROFILE_IMAGE_MAX) {
            return;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "프로필 사진 형식이 올바르지 않거나 너무 큽니다.");
    }

    private void checkDuplicate(Long memberId, String username) {
        if (membersRepository.existsByUsernameAndIdNot(username, memberId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE_USERNAME);
        }
    }

    // 중복 검사와 저장 사이에 다른 회원이 같은 필명을 먼저 저장한 경우, unique 제약 위반도 409로 바꾼다
    private Members saveMember(Members member) {
        try {
            return membersRepository.saveAndFlush(member);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE_USERNAME);
        }
    }
}

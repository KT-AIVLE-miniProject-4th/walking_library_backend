package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.MemberResponse;
import com.aivle.bookapp.dto.MemberUpdateRequest;
import com.aivle.bookapp.dto.ProfileRequest;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.security.LoginMember;
import com.aivle.bookapp.service.BookService;
import com.aivle.bookapp.service.LikesService;
import com.aivle.bookapp.service.MembersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MembersController {

    private final MembersService membersService;
    private final BookService bookService;
    private final LikesService likesService;

    @GetMapping("/me")
    public ResponseEntity<MemberResponse> getMe() {
        Long memberId = LoginMember.requireId();

        Members member = membersService.getMe(memberId);

        return ResponseEntity.ok(MemberResponse.from(member));
    }

    @PatchMapping("/me")
    public ResponseEntity<MemberResponse> updateMe(@Valid @RequestBody MemberUpdateRequest request) {
        Long memberId = LoginMember.requireId();

        Members member = membersService.updateMe(memberId, request);

        return ResponseEntity.ok(MemberResponse.from(member));
    }

    // 필명 사용 가능 여부 (앞뒤 공백 제거 후 2~20자 아니면 400, 내 현재 필명은 사용 가능)
    @GetMapping("/check-username")
    public Map<String, Boolean> checkUsername(@RequestParam String username) {
        Long memberId = LoginMember.requireId();

        return Map.of("available", membersService.isUsernameAvailable(memberId, username));
    }

    // 프로필 만들기 완료 (필명 + 프로필 사진) → profileCompleted = true
    @PutMapping("/me/profile")
    public ResponseEntity<MemberResponse> completeProfile(@RequestBody ProfileRequest request) {
        Long memberId = LoginMember.requireId();

        Members member = membersService.completeProfile(memberId, request);

        return ResponseEntity.ok(MemberResponse.from(member));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(HttpServletRequest request) {
        Long memberId = LoginMember.requireId();
        membersService.deleteMe(memberId);

        // 기존 로그인 세션 조회 및 무효화
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        // 현재 요청의 인증정보 제거
        SecurityContextHolder.clearContext();

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/books")
    public List<BookResponse> myBooks() {
        Long memberId = LoginMember.requireId();

        return bookService.findByMember(memberId).stream().map(BookResponse::from).toList();
    }

    @GetMapping("/me/likes")
    public List<BookResponse> myLikes() {
        Long memberId = LoginMember.requireId();

        return likesService.myLikes(memberId).stream().map(BookResponse::from).toList();
    }
}

package com.aivle.bookapp.service;

import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.repository.MembersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MembersService {

    private final MembersRepository membersRepository;

    public Members getMe(Long memberId) { return null; }

    public Members updateMe(Long memberId, Members request) { return null; }

    public void deleteMe(Long memberId) { }
}
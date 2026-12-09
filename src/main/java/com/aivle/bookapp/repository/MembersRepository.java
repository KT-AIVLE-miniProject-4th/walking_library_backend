package com.aivle.bookapp.repository;

import com.aivle.bookapp.entity.Members;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MembersRepository extends JpaRepository<Members, Long> {
    Optional<Members> findByProviderAndProviderId(String provider, String providerId);

    // 필명 중복 검사: 나(memberId)를 뺀 다른 회원이 이 필명을 쓰는지
    boolean existsByUsernameAndIdNot(String username, Long memberId);
}
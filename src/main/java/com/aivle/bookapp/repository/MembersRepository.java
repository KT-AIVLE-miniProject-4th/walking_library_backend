package com.aivle.bookapp.repository;

import com.aivle.bookapp.entity.Members;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MembersRepository extends JpaRepository<Members, Long> {
    Optional<Members> findByProviderAndProviderId(String provider, String providerId);
}
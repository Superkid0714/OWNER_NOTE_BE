package com.ownernote.auth.repository;

import com.ownernote.auth.domain.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {

    Optional<AuthSession> findByAccessTokenHash(String accessTokenHash);
}

package com.ownernote.auth.service;

import com.ownernote.auth.controller.dto.SessionTokens;
import com.ownernote.auth.domain.AuthSession;
import com.ownernote.auth.repository.AuthSessionRepository;
import com.ownernote.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@Profile("!local")
@RequiredArgsConstructor
public class SessionTokenService {

    private static final Duration ACCESS_TOKEN_LIFETIME = Duration.ofMinutes(15);
    private static final Duration REFRESH_TOKEN_LIFETIME = Duration.ofDays(30);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthSessionRepository sessions;
    private final MemberRepository members;

    public Long authenticate(String accessToken) {
        return sessions.findByAccessTokenHash(hash(accessToken))
                .filter(session -> session.allowsAccessAt(Instant.now()))
                .map(AuthSession::getMemberId)
                .filter(members::existsById)
                .orElseThrow(() -> new AuthException(AuthError.UNAUTHENTICATED));
    }

    public SessionTokens issue(Long memberId) {
        Instant now = Instant.now();
        String accessToken = generateToken();
        String refreshToken = generateToken();

        sessions.save(AuthSession.create(memberId, hash(accessToken), hash(refreshToken),
                now.plus(ACCESS_TOKEN_LIFETIME), now.plus(REFRESH_TOKEN_LIFETIME)));

        return new SessionTokens("Bearer", accessToken, (int) ACCESS_TOKEN_LIFETIME.toSeconds(),
                refreshToken, (int) REFRESH_TOKEN_LIFETIME.toSeconds());
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", exception);
        }
    }
}

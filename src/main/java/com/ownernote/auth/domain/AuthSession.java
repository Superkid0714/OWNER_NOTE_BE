package com.ownernote.auth.domain;

import com.ownernote.global.domain.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthSession extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long authSessionId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, unique = true, length = 64)
    private String accessTokenHash;

    @Column(nullable = false, unique = true, length = 64)
    private String refreshTokenHash;

    @Column(nullable = false)
    private Instant accessTokenExpiresAt;

    @Column(nullable = false)
    private Instant refreshTokenExpiresAt;

    public boolean allowsAccessAt(Instant now) {
        return now.isBefore(accessTokenExpiresAt) && now.isBefore(refreshTokenExpiresAt);
    }

    public static AuthSession create(Long memberId, String accessTokenHash, String refreshTokenHash,
                                     Instant accessTokenExpiresAt, Instant refreshTokenExpiresAt) {
        if (!accessTokenExpiresAt.isBefore(refreshTokenExpiresAt)) {
            throw new IllegalArgumentException("액세스 토큰은 세션보다 먼저 만료되어야 합니다.");
        }
        if (accessTokenHash.equals(refreshTokenHash)) {
            throw new IllegalArgumentException("액세스 토큰과 갱신 토큰은 서로 달라야 합니다.");
        }

        AuthSession session = new AuthSession();
        session.memberId = memberId;
        session.accessTokenHash = accessTokenHash;
        session.refreshTokenHash = refreshTokenHash;
        session.accessTokenExpiresAt = accessTokenExpiresAt;
        session.refreshTokenExpiresAt = refreshTokenExpiresAt;
        return session;
    }
}

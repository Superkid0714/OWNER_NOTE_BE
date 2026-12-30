package com.ownernote.auth.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthSessionTest {

    private final Instant expiresAt = Instant.parse("2026-12-30T00:15:00Z");

    @Test
    @DisplayName("액세스 토큰은 만료 시각 직전까지 유효하고 만료 시각부터 사용할 수 없다")
    void expiresAtAccessTokenDeadline() {
        AuthSession session = AuthSession.create(1L, "access", "refresh", expiresAt, expiresAt.plusSeconds(60));

        assertThat(session.allowsAccessAt(expiresAt.minusNanos(1))).isTrue();
        assertThat(session.allowsAccessAt(expiresAt)).isFalse();
    }

    @Test
    @DisplayName("액세스 토큰과 갱신 토큰에 같은 값을 쓸 수 없다")
    void rejectsIdenticalTokens() {
        assertThatThrownBy(() -> AuthSession.create(1L, "same", "same", expiresAt, expiresAt.plusSeconds(60)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("액세스 토큰은 세션이 만료되기 전에 만료되어야 한다")
    void rejectsAccessTokenOutlivingSession() {
        assertThatThrownBy(() -> AuthSession.create(1L, "access", "refresh", expiresAt, expiresAt.minusSeconds(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

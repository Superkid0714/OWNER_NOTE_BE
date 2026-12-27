package com.ownernote.auth.controller.dto;

/**
 * 생략 가능한 필드: fullName
 */
public record AppleLoginRequest(
        String challengeId,
        String identityToken,
        String authorizationCode,
        AppleFullName fullName
) {
}

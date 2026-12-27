package com.ownernote.auth.controller.dto;

/**
 * 생략 가능한 필드: familyName, givenName
 */
public record AppleFullName(
        String familyName,
        String givenName
) {
}

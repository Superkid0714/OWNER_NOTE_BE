package com.ownernote.auth.service;

import com.ownernote.common.controller.dto.FieldError;
import lombok.Getter;

import java.util.List;

@Getter
public class AuthException extends RuntimeException {

    private final AuthError error;
    private final List<FieldError> details;
    private final String retryAfter;

    public AuthException(AuthError error) {
        this(error, List.of(), null);
    }

    public AuthException(AuthError error, List<FieldError> details) {
        this(error, details, null);
    }

    public AuthException(AuthError error, String retryAfter) {
        this(error, List.of(), retryAfter);
    }

    private AuthException(AuthError error, List<FieldError> details, String retryAfter) {
        super(error.name());
        this.error = error;
        this.details = List.copyOf(details);
        this.retryAfter = retryAfter;
    }
}
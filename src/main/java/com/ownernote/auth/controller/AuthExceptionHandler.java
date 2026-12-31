package com.ownernote.auth.controller;

import com.ownernote.auth.service.AuthError;
import com.ownernote.auth.service.AuthException;
import com.ownernote.common.controller.dto.ErrorDetail;
import com.ownernote.common.controller.dto.ErrorResponse;
import com.ownernote.common.controller.dto.FieldError;
import com.ownernote.member.controller.MemberController;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice(assignableTypes = {
        KakaoLoginController.class, AppleLoginController.class, SessionController.class, MemberController.class
})
public class AuthExceptionHandler {

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ErrorResponse> handle(AuthException exception) {
        ResponseEntity.BodyBuilder response = response(exception.getError());
        if (exception.getError() == AuthError.UNAUTHENTICATED) {
            response.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        if (exception.getRetryAfter() != null) {
            response.header(HttpHeaders.RETRY_AFTER, exception.getRetryAfter());
        }
        return response.body(body(exception.getError(), exception.getDetails()));
    }

    @ExceptionHandler({TransientDataAccessException.class, CannotCreateTransactionException.class})
    public ResponseEntity<ErrorResponse> handleUnavailable() {
        AuthError error = AuthError.AUTH_TEMPORARILY_UNAVAILABLE;
        return response(error).body(body(error, List.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
        log.error("인증 요청 처리 실패: {}", exception.getClass().getSimpleName());
        AuthError error = AuthError.INTERNAL_ERROR;
        return response(error).body(body(error, List.of()));
    }

    private ResponseEntity.BodyBuilder response(AuthError error) {
        return ResponseEntity.status(error.getStatus()).cacheControl(CacheControl.noStore());
    }

    private ErrorResponse body(AuthError error, List<FieldError> details) {
        return new ErrorResponse(new ErrorDetail(error.name(), error.getMessage(), MDC.get("requestId"),
                error.isRetryable(), details));
    }
}

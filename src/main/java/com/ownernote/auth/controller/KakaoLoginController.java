package com.ownernote.auth.controller;

import com.ownernote.auth.controller.dto.KakaoLoginRequest;
import com.ownernote.auth.controller.dto.SocialLoginResult;
import com.ownernote.auth.service.AuthError;
import com.ownernote.auth.service.AuthException;
import com.ownernote.auth.service.KakaoLoginService;
import com.ownernote.common.controller.dto.FieldError;
import com.ownernote.common.controller.dto.FieldErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@RestController
@Profile("!local")
@RequiredArgsConstructor
public class KakaoLoginController {

    private static final int MAX_REQUEST_BYTES = 64 * 1024;
    private static final int MAX_ACCESS_TOKEN_LENGTH = 4096;
    private static final String ACCESS_TOKEN = "accessToken";
    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\S+");

    private final KakaoLoginService loginService;
    private final JsonMapper mapper;

    @PostMapping(path = "/api/v1/auth/social/kakao", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SocialLoginResult> login(HttpServletRequest request) {
        requireJson(request.getContentType());

        KakaoLoginRequest body = parseRequest(request);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(loginService.login(body.accessToken()));
    }

    private void requireJson(String contentType) {
        try {
            if (contentType != null && MediaType.APPLICATION_JSON.equalsTypeAndSubtype(MediaType.parseMediaType(contentType))) {
                return;
            }
        } catch (IllegalArgumentException exception) {
            throw new AuthException(AuthError.UNSUPPORTED_MEDIA_TYPE);
        }
        throw new AuthException(AuthError.UNSUPPORTED_MEDIA_TYPE);
    }

    private KakaoLoginRequest parseRequest(HttpServletRequest request) {
        JsonNode body = readBody(request);
        if (!body.isObject()) {
            throw new AuthException(AuthError.VALIDATION_FAILED, List.of(new FieldError("body", FieldErrorCode.INVALID_TYPE)));
        }

        List<FieldError> errors = new ArrayList<>();
        body.propertyNames().stream()
                .filter(name -> !ACCESS_TOKEN.equals(name))
                .sorted()
                .map(name -> new FieldError(name, FieldErrorCode.UNKNOWN_FIELD))
                .forEach(errors::add);

        JsonNode token = body.path(ACCESS_TOKEN);
        FieldErrorCode tokenError = validateToken(token);
        if (tokenError != null) {
            errors.add(new FieldError(ACCESS_TOKEN, tokenError));
        }
        if (!errors.isEmpty()) {
            throw new AuthException(AuthError.VALIDATION_FAILED, errors);
        }
        return new KakaoLoginRequest(token.asString());
    }

    private JsonNode readBody(HttpServletRequest request) {
        if (request.getContentLengthLong() > MAX_REQUEST_BYTES) {
            throw new AuthException(AuthError.REQUEST_TOO_LARGE);
        }
        try {
            byte[] bytes = request.getInputStream().readNBytes(MAX_REQUEST_BYTES + 1);
            if (bytes.length > MAX_REQUEST_BYTES) {
                throw new AuthException(AuthError.REQUEST_TOO_LARGE);
            }
            JsonNode body = mapper.reader()
                    .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .with(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
                    .readTree(bytes);
            if (body == null || body.isMissingNode()) {
                throw new AuthException(AuthError.INVALID_JSON);
            }
            return body;
        } catch (IOException | JacksonException exception) {
            throw new AuthException(AuthError.INVALID_JSON);
        }
    }

    private FieldErrorCode validateToken(JsonNode token) {
        if (token.isMissingNode() || token.isNull()) {
            return FieldErrorCode.REQUIRED;
        }
        if (!token.isString()) {
            return FieldErrorCode.INVALID_TYPE;
        }
        String value = token.asString();
        if (value.isBlank()) {
            return FieldErrorCode.BLANK;
        }
        if (value.length() > MAX_ACCESS_TOKEN_LENGTH) {
            return FieldErrorCode.MAX_LENGTH_EXCEEDED;
        }
        if (!TOKEN_PATTERN.matcher(value).matches()) {
            return FieldErrorCode.INVALID_VALUE;
        }
        return null;
    }
}

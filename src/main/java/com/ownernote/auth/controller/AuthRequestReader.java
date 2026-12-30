package com.ownernote.auth.controller;

import com.ownernote.auth.service.AuthError;
import com.ownernote.auth.service.AuthException;
import com.ownernote.common.controller.dto.FieldError;
import com.ownernote.common.controller.dto.FieldErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
@Profile("!local")
@RequiredArgsConstructor
class AuthRequestReader {

    private static final int MAX_REQUEST_BYTES = 64 * 1024;
    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\S+");

    private final JsonMapper mapper;

    String readToken(HttpServletRequest request, String field, int maxLength) {
        requireJson(request.getContentType());
        JsonNode body = readBody(request);
        if (!body.isObject()) {
            throw new AuthException(AuthError.VALIDATION_FAILED, List.of(new FieldError("body", FieldErrorCode.INVALID_TYPE)));
        }

        List<FieldError> errors = new ArrayList<>();
        body.propertyNames().stream()
                .filter(name -> !field.equals(name))
                .sorted()
                .map(name -> new FieldError(name, FieldErrorCode.UNKNOWN_FIELD))
                .forEach(errors::add);

        JsonNode token = body.path(field);
        FieldErrorCode tokenError = validateToken(token, maxLength);
        if (tokenError != null) {
            errors.add(new FieldError(field, tokenError));
        }
        if (!errors.isEmpty()) {
            throw new AuthException(AuthError.VALIDATION_FAILED, errors);
        }
        return token.asString();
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

    private FieldErrorCode validateToken(JsonNode token, int maxLength) {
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
        if (value.length() > maxLength) {
            return FieldErrorCode.MAX_LENGTH_EXCEEDED;
        }
        if (!TOKEN_PATTERN.matcher(value).matches()) {
            return FieldErrorCode.INVALID_VALUE;
        }
        return null;
    }
}

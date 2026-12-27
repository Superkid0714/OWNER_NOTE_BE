package com.ownernote.estimate.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 생략 가능한 필드: message
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResendEstimateRequest(
        String estimateId,
        SendChannel channel,
        String message
) {
}

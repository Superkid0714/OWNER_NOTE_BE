package com.ownernote.estimate.controller.dto;

/**
 * 생략 가능한 필드: message
 */
public record ResendEstimateRequest(
        String estimateId,
        SendChannel channel,
        String message
) {
}

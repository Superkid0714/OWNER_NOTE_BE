package com.ownernote.estimate.controller.dto;

/**
 * 화면에서 확인한 견적서 ID를 보냅니다. 수정본이 저장되면 ID가 달라집니다.
 */
public record EstimateReferenceRequest(String estimateId) {
}

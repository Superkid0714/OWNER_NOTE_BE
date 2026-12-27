package com.ownernote.estimate.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 생략 가능한 필드: depositAmount
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EstimatePreviewRequest(
        String title,
        List<EstimateItemRequest> items,
        VatType vatType,
        DepositType depositType,
        Long depositAmount
) {
}

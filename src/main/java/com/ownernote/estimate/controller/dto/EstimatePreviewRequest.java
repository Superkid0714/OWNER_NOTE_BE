package com.ownernote.estimate.controller.dto;

import java.util.List;

/**
 * 생략 가능한 필드: depositAmount
 */
public record EstimatePreviewRequest(
        String title,
        List<EstimateItemRequest> items,
        VatType vatType,
        DepositType depositType,
        Long depositAmount
) {
}

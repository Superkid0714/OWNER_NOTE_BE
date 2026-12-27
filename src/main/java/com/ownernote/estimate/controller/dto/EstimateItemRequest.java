package com.ownernote.estimate.controller.dto;

import java.math.BigDecimal;

/**
 * 생략 가능한 필드: unit, catalogItemId
 */
public record EstimateItemRequest(
        String name,
        BigDecimal quantity,
        String unit,
        Long unitPrice,
        String catalogItemId
) {
}

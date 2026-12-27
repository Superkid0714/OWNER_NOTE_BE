package com.ownernote.estimate.controller.dto;

import java.math.BigDecimal;

/**
 * 생략 가능한 필드: unit
 */
public record EstimateItemResponse(
        String name,
        BigDecimal quantity,
        String unit,
        Long unitPrice,
        Integer displayOrder,
        Long lineAmount
) {
}

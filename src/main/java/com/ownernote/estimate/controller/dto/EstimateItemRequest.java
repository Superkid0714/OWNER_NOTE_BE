package com.ownernote.estimate.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

/**
 * 생략 가능한 필드: unit, catalogItemId
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EstimateItemRequest(
        String name,
        BigDecimal quantity,
        String unit,
        Long unitPrice,
        String catalogItemId
) {
}

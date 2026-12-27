package com.ownernote.invoice.controller.dto;

import java.math.BigDecimal;

/**
 * 생략 가능한 필드: reason
 */
public record InvoiceAdjustmentRequest(
        AdjustmentType adjustmentType,
        String title,
        String reason,
        BigDecimal quantity,
        Long unitPrice
) {
}

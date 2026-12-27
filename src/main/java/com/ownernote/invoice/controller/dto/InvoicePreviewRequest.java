package com.ownernote.invoice.controller.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * 생략 가능한 필드: paymentDueDate, customerNote
 */
public record InvoicePreviewRequest(
        String estimateId,
        List<InvoiceAdjustmentRequest> adjustments,
        LocalDate paymentDueDate,
        String customerNote
) {
}

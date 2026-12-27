package com.ownernote.deal.controller.dto;

import com.ownernote.invoice.controller.dto.InvoiceAction;

import java.time.OffsetDateTime;

/**
 * 생략 가능한 필드: workConfirmedAt, workCompletedAt, invoiceAction, fullyPaidAt
 */
public record WorkProgressResponse(
        String dealId,
        DealStage stage,
        OffsetDateTime workConfirmedAt,
        OffsetDateTime workCompletedAt,
        InvoiceAction invoiceAction,
        OffsetDateTime fullyPaidAt,
        Long receivedAmount,
        Long remainingAmount
) {
}

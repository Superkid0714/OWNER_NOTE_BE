package com.ownernote.invoice.controller.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 생략 가능한 필드: paymentDueDate, customerNote
 * receivedAmountAtIssue와 invoiceAmount는 청구 당시의 금액입니다.
 */
public record InvoiceResponse(
        String invoiceId,
        String invoiceNumber,
        Long supplyAmount,
        Long vatAmount,
        Long totalAmount,
        Long invoiceAmount,
        List<InvoiceAdjustmentResponse> adjustments,
        LocalDate paymentDueDate,
        String customerNote,
        OffsetDateTime sendRequestedAt,
        Long receivedAmountAtIssue
) {
}

package com.ownernote.deal.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ownernote.estimate.controller.dto.EstimateResponse;
import com.ownernote.invoice.controller.dto.InvoiceAction;
import com.ownernote.payment.controller.dto.PaymentResponse;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 생략 가능한 필드: workScheduledAt, paymentDueDate, workConfirmedAt, workCompletedAt, invoiceAction, fullyPaidAt, invoiceId
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DealDetailResponse(
        String dealId,
        String name,
        DealStage stage,
        OffsetDateTime workScheduledAt,
        LocalDate paymentDueDate,
        Long receivedAmount,
        Long remainingAmount,
        OffsetDateTime workConfirmedAt,
        OffsetDateTime workCompletedAt,
        InvoiceAction invoiceAction,
        OffsetDateTime fullyPaidAt,
        EstimateResponse estimate,
        String shareUrl,
        List<PaymentResponse> payments,
        String invoiceId
) {
}

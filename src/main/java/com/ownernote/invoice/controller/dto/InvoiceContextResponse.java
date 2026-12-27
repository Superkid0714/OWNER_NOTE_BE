package com.ownernote.invoice.controller.dto;

import com.ownernote.estimate.controller.dto.EstimateResponse;

import java.time.LocalDate;

/**
 * 생략 가능한 필드: paymentDueDate
 */
public record InvoiceContextResponse(
        EstimateResponse estimate,
        Long receivedAmount,
        Long remainingAmount,
        LocalDate paymentDueDate
) {
}

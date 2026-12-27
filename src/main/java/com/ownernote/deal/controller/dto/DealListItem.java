package com.ownernote.deal.controller.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * 생략 가능한 필드: workScheduledAt, paymentDueDate
 */
public record DealListItem(
        String dealId,
        String name,
        DealStage stage,
        OffsetDateTime workScheduledAt,
        LocalDate paymentDueDate,
        Long receivedAmount,
        Long remainingAmount
) {
}

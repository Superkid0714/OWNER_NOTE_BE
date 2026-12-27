package com.ownernote.estimate.controller.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 생략 가능한 필드: workAddress, workScheduledAt, depositAmount, paymentDueDate, customerNote, message
 */
public record CreateDealRequest(
        String title,
        EstimateCustomerRequest customer,
        String workAddress,
        OffsetDateTime workScheduledAt,
        List<EstimateItemRequest> items,
        VatType vatType,
        DepositType depositType,
        Long depositAmount,
        LocalDate paymentDueDate,
        String customerNote,
        SendChannel channel,
        String message
) {
}

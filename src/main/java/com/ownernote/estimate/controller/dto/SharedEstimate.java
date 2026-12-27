package com.ownernote.estimate.controller.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 생략 가능한 필드: acceptedBy, acceptedAt, workAddress, workScheduledAt, paymentDueDate, customerNote
 */
public record SharedEstimate(
        String estimateId,
        EstimateStatus status,
        AcceptedBy acceptedBy,
        OffsetDateTime acceptedAt,
        String estimateNumber,
        String title,
        String workAddress,
        OffsetDateTime workScheduledAt,
        List<EstimateItemResponse> items,
        VatType vatType,
        DepositType depositType,
        Long depositAmount,
        LocalDate paymentDueDate,
        String customerNote,
        Long supplyAmount,
        Long vatAmount,
        Long totalAmount,
        SupplierSnapshot supplier,
        SharedCustomer customer
) {
}

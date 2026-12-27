package com.ownernote.estimate.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 생략 가능한 필드: customer, workAddress, workScheduledAt, depositAmount, paymentDueDate, customerNote, message, supplier
 * supplier는 이 견적서에만 적용합니다. 고객 정보는 생략할 수 있습니다.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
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
        String message,
        SupplierSnapshot supplier
) {
}

package com.ownernote.payment.controller.dto;

import java.time.LocalDate;

/**
 * 생략 가능한 필드: fromDate, toDate, month, page, size
 */
public record SettlementQuery(
        LocalDate fromDate,
        LocalDate toDate,
        String month,
        Integer page,
        Integer size
) {
}

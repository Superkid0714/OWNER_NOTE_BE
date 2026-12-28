package com.ownernote.payment.controller.dto;

public record SettlementDueCounts(
        Integer allCount,
        Integer overdueCount,
        Integer todayCount,
        Integer thisWeekCount
) {
}

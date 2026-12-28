package com.ownernote.deal.controller.dto;

public record DealSummaryResponse(
        Integer estimateCount,
        Integer inProgressCount,
        Integer workCompletedCount,
        Integer awaitingPaymentCount,
        Integer overdueCount,
        Boolean hasDeals,
        Integer todayWorkCount,
        Integer beforeInvoiceCount
) {
}

package com.ownernote.invoice.controller.dto;

import com.ownernote.deal.controller.dto.DealStage;

/**
 * 생략 가능한 필드: invoice, shareUrl
 */
public record SendInvoiceResponse(
        String dealId,
        DealStage stage,
        InvoiceAction invoiceAction,
        InvoiceResponse invoice,
        String shareUrl
) {
}

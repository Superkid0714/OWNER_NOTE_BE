package com.ownernote.estimate.controller.dto;

import com.ownernote.invoice.controller.dto.InvoiceResponse;

/**
 * 생략 가능한 필드: invoice
 */
public record SharedDocumentResponse(
        SharedEstimate estimate,
        InvoiceResponse invoice
) {
}

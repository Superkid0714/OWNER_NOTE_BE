package com.ownernote.business.controller.dto;

import com.ownernote.estimate.controller.dto.VatType;

/**
 * 생략 가능한 필드: bank, accountNumber, accountHolder, registrationNumber, representativeName, address, businessType, businessItem
 */
public record BusinessResponse(
        String businessId,
        String displayName,
        String phone,
        String bank,
        String accountNumber,
        String accountHolder,
        String registrationNumber,
        String representativeName,
        String address,
        String businessType,
        String businessItem,
        VatType defaultVatType
) {
}

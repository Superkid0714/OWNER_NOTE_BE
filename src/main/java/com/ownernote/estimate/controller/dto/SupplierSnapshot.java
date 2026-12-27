package com.ownernote.estimate.controller.dto;

/**
 * 생략 가능한 필드: bank, accountNumber, accountHolder, registrationNumber
 */
public record SupplierSnapshot(
        String displayName,
        String phone,
        String bank,
        String accountNumber,
        String accountHolder,
        String registrationNumber
) {
}

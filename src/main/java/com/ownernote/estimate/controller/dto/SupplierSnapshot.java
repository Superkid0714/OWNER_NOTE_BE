package com.ownernote.estimate.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 생략 가능한 필드: registrationNumber
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SupplierSnapshot(
        String displayName,
        String phone,
        String bank,
        String accountNumber,
        String accountHolder,
        String registrationNumber,
        String representativeName,
        String address,
        String businessType,
        String businessItem
) {
}

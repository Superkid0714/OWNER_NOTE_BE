package com.ownernote.customer.controller.dto;

/**
 * 생략 가능한 필드: companyName, registrationNumber, phone, defaultAddress
 */
public record CustomerResponse(
        String customerId,
        String name,
        CustomerType customerType,
        String companyName,
        String registrationNumber,
        String phone,
        String defaultAddress
) {
}

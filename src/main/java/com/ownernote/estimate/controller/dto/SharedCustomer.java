package com.ownernote.estimate.controller.dto;

import com.ownernote.customer.controller.dto.CustomerType;

/**
 * 생략 가능한 필드: companyName, registrationNumber
 */
public record SharedCustomer(
        String name,
        CustomerType customerType,
        String companyName,
        String registrationNumber
) {
}

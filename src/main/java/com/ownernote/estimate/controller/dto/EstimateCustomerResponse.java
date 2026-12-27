package com.ownernote.estimate.controller.dto;

import com.ownernote.customer.controller.dto.CustomerType;

/**
 * 생략 가능한 필드: companyName, registrationNumber, phone, customerId
 */
public record EstimateCustomerResponse(
        String name,
        CustomerType customerType,
        String companyName,
        String registrationNumber,
        String phone,
        String customerId
) {
}

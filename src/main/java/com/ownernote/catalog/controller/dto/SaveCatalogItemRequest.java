package com.ownernote.catalog.controller.dto;

/**
 * 생략 가능한 필드: unit
 */
public record SaveCatalogItemRequest(
        String name,
        Long defaultPrice,
        String unit
) {
}

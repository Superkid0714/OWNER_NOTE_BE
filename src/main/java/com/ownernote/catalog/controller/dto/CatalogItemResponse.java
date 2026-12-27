package com.ownernote.catalog.controller.dto;

/**
 * 생략 가능한 필드: unit
 */
public record CatalogItemResponse(
        String catalogItemId,
        String name,
        Long defaultPrice,
        String unit
) {
}

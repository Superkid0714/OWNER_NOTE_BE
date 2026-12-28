package com.ownernote.deal.controller.dto;

/**
 * 생략 가능한 필드: stage, page, size
 */
public record DealListQuery(
        DealStage stage,
        Integer page,
        Integer size
) {
}

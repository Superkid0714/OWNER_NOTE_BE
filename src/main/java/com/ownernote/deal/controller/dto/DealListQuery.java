package com.ownernote.deal.controller.dto;

/**
 * 생략 가능한 필드: stage, sort, page, size
 */
public record DealListQuery(
        DealStage stage,
        DealSort sort,
        Integer page,
        Integer size
) {
}

package com.ownernote.payment.controller.dto;

import java.time.LocalDate;

/**
 * 생략 가능한 필드: paidDate
 * 입금일을 생략하면 서버가 한국 시간 기준 오늘로 기록합니다.
 */
public record RecordPaymentRequest(
        Long amount,
        LocalDate paidDate,
        PaymentMethod paymentMethod
) {
}

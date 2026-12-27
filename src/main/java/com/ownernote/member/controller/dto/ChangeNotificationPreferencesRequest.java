package com.ownernote.member.controller.dto;

/**
 * 생략 가능한 필드: estimateNotificationsEnabled, paymentDueNotificationsEnabled
 */
public record ChangeNotificationPreferencesRequest(
        Boolean estimateNotificationsEnabled,
        Boolean paymentDueNotificationsEnabled
) {
}

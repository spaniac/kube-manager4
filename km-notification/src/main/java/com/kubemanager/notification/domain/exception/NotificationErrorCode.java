package com.kubemanager.notification.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationErrorCode implements KmErrorCode {

    CHANNEL_NOT_FOUND          ("KM-NTF-N001", 404, "알림 채널을 찾을 수 없습니다."),
    CHANNEL_NAME_DUPLICATE     ("KM-NTF-C001", 409, "이미 존재하는 채널 이름입니다."),
    SUBSCRIPTION_NOT_FOUND     ("KM-NTF-N002", 404, "알림 구독을 찾을 수 없습니다."),
    SUBSCRIPTION_DUPLICATE     ("KM-NTF-C002", 409, "이미 존재하는 구독 설정입니다."),
    NOTIFICATION_NOT_FOUND     ("KM-NTF-N003", 404, "알림을 찾을 수 없습니다."),
    CHANNEL_TEST_FAILED        ("KM-NTF-S001", 500, "채널 테스트 발송에 실패했습니다."),
    CHANNEL_SEND_FAILED        ("KM-NTF-S002", 500, "알림 발송에 실패했습니다."),
    INVALID_CHANNEL_CONFIG     ("KM-NTF-V001", 400, "채널 설정이 올바르지 않습니다."),
    SILENCE_NOT_FOUND          ("KM-NTF-N004", 404, "알림 무음 설정을 찾을 수 없습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

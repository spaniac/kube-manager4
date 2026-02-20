package com.kubemanager.common.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements KmErrorCode {

    UNAUTHORIZED          ("KM-CMN-A001", 401, "인증 토큰이 없습니다."),
    TOKEN_EXPIRED         ("KM-CMN-A002", 401, "인증 토큰이 만료되었습니다."),
    TOKEN_INVALID         ("KM-CMN-A003", 401, "유효하지 않은 인증 토큰입니다."),
    FORBIDDEN             ("KM-CMN-P001", 403, "권한이 부족합니다."),
    RESOURCE_ACCESS_DENIED("KM-CMN-P002", 403, "리소스 접근이 거부되었습니다."),
    VALIDATION_FAILED     ("KM-CMN-V001", 400, "요청 데이터 검증에 실패했습니다."),
    REQUIRED_PARAM_MISSING("KM-CMN-V002", 400, "필수 파라미터가 누락되었습니다."),
    INVALID_PARAM_FORMAT  ("KM-CMN-V003", 400, "잘못된 파라미터 형식입니다."),
    NOT_FOUND             ("KM-CMN-N001", 404, "요청한 리소스를 찾을 수 없습니다."),
    CONFLICT              ("KM-CMN-C001", 409, "리소스가 이미 존재합니다."),
    OPTIMISTIC_LOCK       ("KM-CMN-C002", 409, "낙관적 잠금 충돌이 발생했습니다."),
    INTERNAL_ERROR        ("KM-CMN-S001", 500, "내부 서버 오류가 발생했습니다."),
    SERVICE_UNAVAILABLE   ("KM-CMN-S002", 503, "서비스를 일시적으로 사용할 수 없습니다."),
    GATEWAY_TIMEOUT       ("KM-CMN-S003", 504, "게이트웨이 타임아웃이 발생했습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

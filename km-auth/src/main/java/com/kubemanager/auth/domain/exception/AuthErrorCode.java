package com.kubemanager.auth.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements KmErrorCode {

    INVALID_CREDENTIALS    ("KM-AUTH-A001", 401, "아이디 또는 비밀번호가 일치하지 않습니다."),
    ACCOUNT_DISABLED       ("KM-AUTH-A002", 401, "비활성화된 계정입니다."),
    REFRESH_TOKEN_INVALID  ("KM-AUTH-A003", 401, "리프레시 토큰이 만료되었거나 유효하지 않습니다."),
    ACCOUNT_LOCKED         ("KM-AUTH-A004", 423, "계정이 잠겼습니다. 잠시 후 다시 시도하세요."),
    PASSWORD_POLICY_VIOLATION("KM-AUTH-V001", 400, "비밀번호 정책을 충족하지 않습니다."),
    USERNAME_DUPLICATE     ("KM-AUTH-C001", 409, "이미 사용 중인 사용자명입니다."),
    EMAIL_DUPLICATE        ("KM-AUTH-C002", 409, "이미 사용 중인 이메일입니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

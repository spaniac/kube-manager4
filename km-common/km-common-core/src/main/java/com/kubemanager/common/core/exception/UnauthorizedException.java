package com.kubemanager.common.core.exception;

public class UnauthorizedException extends KmException {

    public UnauthorizedException(KmErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public UnauthorizedException() {
        super(CommonErrorCode.UNAUTHORIZED);
    }
}

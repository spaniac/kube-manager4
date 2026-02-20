package com.kubemanager.common.core.exception;

public class ForbiddenException extends KmException {

    public ForbiddenException(KmErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public ForbiddenException() {
        super(CommonErrorCode.FORBIDDEN);
    }
}

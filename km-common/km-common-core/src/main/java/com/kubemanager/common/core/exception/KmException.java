package com.kubemanager.common.core.exception;

import lombok.Getter;

@Getter
public class KmException extends RuntimeException {

    private final KmErrorCode errorCode;
    private final Object[] args;

    public KmException(KmErrorCode errorCode, Object... args) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.args = args;
    }

    public KmException(KmErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.args = args;
    }

    public int getHttpStatus() {
        return errorCode.getHttpStatus();
    }

    public String getCode() {
        return errorCode.getCode();
    }
}

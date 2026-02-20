package com.kubemanager.common.core.exception;

public class ValidationException extends KmException {

    public ValidationException(KmErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public ValidationException(String message) {
        super(CommonErrorCode.VALIDATION_FAILED, message);
    }
}

package com.kubemanager.common.core.exception;

public class ConflictException extends KmException {

    public ConflictException(KmErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public ConflictException(String resourceName, Object identifier) {
        super(CommonErrorCode.CONFLICT, resourceName, identifier);
    }
}

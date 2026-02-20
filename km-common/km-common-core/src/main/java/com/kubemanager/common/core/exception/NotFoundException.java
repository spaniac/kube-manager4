package com.kubemanager.common.core.exception;

public class NotFoundException extends KmException {

    public NotFoundException(KmErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public NotFoundException(String resourceName, Object id) {
        super(CommonErrorCode.NOT_FOUND, resourceName, id);
    }
}

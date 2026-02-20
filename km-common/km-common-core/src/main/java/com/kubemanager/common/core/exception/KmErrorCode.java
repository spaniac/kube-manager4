package com.kubemanager.common.core.exception;

public interface KmErrorCode {

    String getCode();

    int getHttpStatus();

    String getMessage();
}

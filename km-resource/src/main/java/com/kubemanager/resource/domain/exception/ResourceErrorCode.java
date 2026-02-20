package com.kubemanager.resource.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResourceErrorCode implements KmErrorCode {

    INVALID_YAML_FORMAT     ("KM-RES-V001", 400, "유효하지 않은 YAML 형식입니다."),
    K8S_VALIDATION_FAILED   ("KM-RES-V002", 400, "K8s 스키마 검증에 실패했습니다."),
    K8S_RBAC_DENIED         ("KM-RES-P001", 403, "K8s RBAC 권한이 부족합니다."),
    RESOURCE_NOT_FOUND      ("KM-RES-N001", 404, "리소스를 찾을 수 없습니다."),
    K8S_API_ERROR           ("KM-RES-K001", 502, "K8s API 오류가 발생했습니다."),
    RESOURCE_VERSION_CONFLICT("KM-RES-K004", 409, "리소스 버전 충돌이 발생했습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

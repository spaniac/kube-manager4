package com.kubemanager.common.kubernetes.exception;

import com.kubemanager.common.core.exception.KmErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum KubernetesErrorCode implements KmErrorCode {

    K8S_API_ERROR           ("KM-K8S-K001", 502, "K8s API 오류가 발생했습니다."),
    K8S_AUTH_FAILED         ("KM-K8S-K002", 502, "K8s API 인증에 실패했습니다."),
    K8S_RBAC_DENIED         ("KM-K8S-K003", 403, "K8s RBAC 권한이 부족합니다."),
    K8S_RESOURCE_NOT_FOUND  ("KM-K8S-K004", 404, "K8s 리소스를 찾을 수 없습니다."),
    K8S_RESOURCE_CONFLICT   ("KM-K8S-K005", 409, "K8s 리소스 충돌이 발생했습니다."),
    K8S_VALIDATION_FAILED   ("KM-K8S-K006", 400, "K8s 리소스 검증에 실패했습니다."),
    K8S_CONNECTION_FAILED   ("KM-K8S-K007", 502, "K8s API 서버 연결에 실패했습니다."),
    K8S_TIMEOUT             ("KM-K8S-K008", 504, "K8s API 요청 타임아웃이 발생했습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

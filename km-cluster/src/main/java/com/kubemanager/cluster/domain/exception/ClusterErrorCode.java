package com.kubemanager.cluster.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ClusterErrorCode implements KmErrorCode {

    CLUSTER_NOT_FOUND       ("KM-CLU-N001", 404, "클러스터를 찾을 수 없습니다."),
    CLUSTER_NAME_DUPLICATE  ("KM-CLU-C001", 409, "이미 존재하는 클러스터 이름입니다."),
    K8S_CONNECTION_FAILED   ("KM-CLU-K001", 502, "K8s API 연결에 실패했습니다."),
    K8S_AUTH_FAILED         ("KM-CLU-K002", 502, "K8s API 인증에 실패했습니다."),
    K8S_TIMEOUT             ("KM-CLU-K003", 504, "K8s API 요청 타임아웃이 발생했습니다."),
    INVALID_KUBECONFIG      ("KM-CLU-V001", 400, "유효하지 않은 kubeconfig 형식입니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

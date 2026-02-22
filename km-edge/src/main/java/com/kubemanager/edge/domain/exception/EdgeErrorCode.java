package com.kubemanager.edge.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EdgeErrorCode implements KmErrorCode {

    EDGE_NODE_NOT_FOUND         ("KM-EDG-N001", 404, "엣지 노드를 찾을 수 없습니다."),
    DEVICE_NOT_FOUND            ("KM-EDG-N002", 404, "디바이스를 찾을 수 없습니다."),
    DEVICE_MODEL_NOT_FOUND      ("KM-EDG-N003", 404, "디바이스 모델을 찾을 수 없습니다."),
    CLUSTER_NOT_FOUND           ("KM-EDG-N004", 404, "클러스터를 찾을 수 없습니다."),
    DEVICE_MODEL_NAME_DUPLICATE ("KM-EDG-C001", 409, "이미 존재하는 디바이스 모델 이름입니다."),
    DEVICE_NAME_DUPLICATE       ("KM-EDG-C002", 409, "이미 존재하는 디바이스 이름입니다."),
    CLOUDCORE_UNAVAILABLE       ("KM-EDG-P001", 503, "CloudCore에 연결할 수 없습니다."),
    KUBEEDGE_CRD_FAILED         ("KM-EDG-P002", 502, "KubeEdge CRD 작업에 실패했습니다."),
    ONBOARDING_FAILED           ("KM-EDG-P003", 500, "엣지 노드 온보딩에 실패했습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

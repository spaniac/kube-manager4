package com.kubemanager.monitor.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MonitorErrorCode implements KmErrorCode {

    DASHBOARD_NOT_FOUND         ("KM-MON-N001", 404, "대시보드를 찾을 수 없습니다."),
    DASHBOARD_NAME_DUPLICATE    ("KM-MON-C001", 409, "이미 존재하는 대시보드 이름입니다."),
    ALERT_RULE_NOT_FOUND        ("KM-MON-N002", 404, "알림 규칙을 찾을 수 없습니다."),
    CLUSTER_NOT_FOUND           ("KM-MON-N003", 404, "클러스터를 찾을 수 없습니다."),
    PROMETHEUS_QUERY_FAILED     ("KM-MON-P001", 502, "Prometheus 쿼리 실행에 실패했습니다."),
    PROMETHEUS_UNAVAILABLE      ("KM-MON-P002", 503, "Prometheus 서버에 연결할 수 없습니다."),
    INVALID_PROMQL              ("KM-MON-V001", 400, "유효하지 않은 PromQL 쿼리입니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

package com.kubemanager.logging.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LoggingErrorCode implements KmErrorCode {

    AUDIT_LOG_NOT_FOUND     ("KM-LOG-N001", 404, "감사 로그를 찾을 수 없습니다."),
    LOG_SEARCH_FAILED       ("KM-LOG-S001", 500, "로그 검색에 실패했습니다."),
    POD_LOG_FETCH_FAILED    ("KM-LOG-K001", 500, "Pod 로그 조회에 실패했습니다."),
    CLUSTER_NOT_FOUND       ("KM-LOG-N002", 404, "클러스터를 찾을 수 없습니다."),
    INVALID_DATE_RANGE      ("KM-LOG-V001", 400, "시작일은 종료일보다 이전이어야 합니다."),
    KAFKA_EVENT_PARSE_FAILED("KM-LOG-E001", 500, "Kafka 이벤트 파싱에 실패했습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

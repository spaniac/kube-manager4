package com.kubemanager.devops.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DevopsErrorCode implements KmErrorCode {

    PIPELINE_NOT_FOUND          ("KM-DEV-N001", 404, "파이프라인을 찾을 수 없습니다."),
    PIPELINE_NAME_DUPLICATE     ("KM-DEV-C001", 409, "이미 존재하는 파이프라인 이름입니다."),
    PIPELINE_RUN_NOT_FOUND      ("KM-DEV-N002", 404, "파이프라인 실행을 찾을 수 없습니다."),
    PIPELINE_RUN_FAILED         ("KM-DEV-P001", 500, "파이프라인 실행에 실패했습니다."),
    PIPELINE_DISABLED           ("KM-DEV-V001", 400, "비활성화된 파이프라인입니다."),
    PIPELINE_CANCEL_FAILED      ("KM-DEV-P002", 500, "파이프라인 실행 취소에 실패했습니다."),
    GIT_REPOSITORY_NOT_FOUND    ("KM-DEV-N003", 404, "Git 저장소를 찾을 수 없습니다."),
    GIT_REPOSITORY_DUPLICATE    ("KM-DEV-C002", 409, "이미 존재하는 Git 저장소 이름입니다."),
    GIT_CREDENTIAL_NOT_FOUND    ("KM-DEV-N004", 404, "Git 자격증명을 찾을 수 없습니다."),
    GIT_CREDENTIAL_DUPLICATE    ("KM-DEV-C003", 409, "이미 존재하는 자격증명 이름입니다."),
    ARGOCD_APP_NOT_FOUND        ("KM-DEV-N005", 404, "Argo CD 애플리케이션을 찾을 수 없습니다."),
    ARGOCD_SYNC_FAILED          ("KM-DEV-P003", 500, "Argo CD 동기화에 실패했습니다."),
    CLUSTER_NOT_FOUND           ("KM-DEV-N006", 404, "클러스터를 찾을 수 없습니다."),
    WEBHOOK_INVALID_SIGNATURE   ("KM-DEV-A001", 401, "유효하지 않은 Webhook 서명입니다."),
    TEKTON_OPERATION_FAILED     ("KM-DEV-P004", 502, "Tekton 작업 실행에 실패했습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

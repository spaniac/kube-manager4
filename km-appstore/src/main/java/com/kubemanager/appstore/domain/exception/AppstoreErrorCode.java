package com.kubemanager.appstore.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AppstoreErrorCode implements KmErrorCode {

    TEMPLATE_NOT_FOUND          ("KM-APP-N001", 404, "앱 템플릿을 찾을 수 없습니다."),
    VERSION_NOT_FOUND           ("KM-APP-N002", 404, "앱 버전을 찾을 수 없습니다."),
    RELEASE_NOT_FOUND           ("KM-APP-N003", 404, "앱 릴리스를 찾을 수 없습니다."),
    CHART_REPO_NOT_FOUND        ("KM-APP-N004", 404, "Chart 레포지토리를 찾을 수 없습니다."),
    CATEGORY_NOT_FOUND          ("KM-APP-N005", 404, "카테고리를 찾을 수 없습니다."),
    CHART_REPO_NAME_DUPLICATE   ("KM-APP-C001", 409, "이미 존재하는 레포지토리 이름입니다."),
    RELEASE_NAME_DUPLICATE      ("KM-APP-C002", 409, "이미 존재하는 릴리스 이름입니다."),
    HELM_INSTALL_FAILED         ("KM-APP-H001", 500, "Helm 설치에 실패했습니다."),
    HELM_UPGRADE_FAILED         ("KM-APP-H002", 500, "Helm 업그레이드에 실패했습니다."),
    HELM_UNINSTALL_FAILED       ("KM-APP-H003", 500, "Helm 삭제에 실패했습니다."),
    CLUSTER_NOT_FOUND           ("KM-APP-N006", 404, "클러스터를 찾을 수 없습니다."),
    SYNC_IN_PROGRESS            ("KM-APP-S001", 409, "레포지토리 동기화가 이미 진행 중입니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

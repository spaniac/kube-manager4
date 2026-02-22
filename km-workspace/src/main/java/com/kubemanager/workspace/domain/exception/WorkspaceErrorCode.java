package com.kubemanager.workspace.domain.exception;

import com.kubemanager.common.core.exception.KmErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkspaceErrorCode implements KmErrorCode {

    WORKSPACE_NOT_FOUND         ("KM-WKS-N001", 404, "워크스페이스를 찾을 수 없습니다."),
    WORKSPACE_NAME_DUPLICATE    ("KM-WKS-C001", 409, "이미 존재하는 워크스페이스 이름입니다."),
    WORKSPACE_MEMBER_EXISTS     ("KM-WKS-C002", 409, "이미 워크스페이스 멤버입니다."),
    WORKSPACE_MEMBER_NOT_FOUND  ("KM-WKS-N002", 404, "워크스페이스 멤버를 찾을 수 없습니다."),
    NAMESPACE_ALREADY_BOUND     ("KM-WKS-C003", 409, "이미 바인딩된 네임스페이스입니다."),
    QUOTA_EXCEEDED              ("KM-WKS-V001", 400, "워크스페이스 쿼터를 초과했습니다.");

    private final String code;
    private final int httpStatus;
    private final String message;
}

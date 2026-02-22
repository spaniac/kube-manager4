package com.kubemanager.appstore.domain.model;

public enum ReleaseStatus {
    DEPLOYED,
    FAILED,
    PENDING_INSTALL,
    PENDING_UPGRADE,
    PENDING_ROLLBACK,
    UNINSTALLING,
    SUPERSEDED,
    UNINSTALLED
}

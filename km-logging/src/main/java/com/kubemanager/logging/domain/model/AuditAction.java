package com.kubemanager.logging.domain.model;

public enum AuditAction {
    CREATE,
    UPDATE,
    DELETE,
    EXEC,
    APPLY,
    LOGIN,
    LOGOUT,
    LOGIN_FAILED,
    REGISTER,
    DEREGISTER,
    SCALE,
    ROLLBACK
}

package com.kubemanager.logging.application.port.in;

import com.kubemanager.logging.domain.model.AuditLog;

public interface GetAuditLogUseCase {

    AuditLog getById(Long id);
}

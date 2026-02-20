package com.kubemanager.resource.application.port.in;

import com.kubemanager.resource.domain.model.AccessReviewResult;

public interface CheckAccessUseCase {

    record AccessReviewCommand(
            String clusterId,
            String namespace,
            String resource,
            String verb,
            String group
    ) {}

    AccessReviewResult checkAccess(AccessReviewCommand command);
}

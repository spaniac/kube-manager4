package com.kubemanager.devops.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.CredentialType;
import com.kubemanager.devops.domain.model.GitCredential;

public interface ManageCredentialUseCase {

    record CreateCredentialCommand(
            String name,
            Long workspaceId,
            CredentialType credentialType,
            String data,
            Long createdBy
    ) {}

    GitCredential create(CreateCredentialCommand command);

    GitCredential getById(Long id);

    PageResponse<GitCredential> list(PageRequest pageRequest, Long workspaceId);

    void delete(Long id);
}

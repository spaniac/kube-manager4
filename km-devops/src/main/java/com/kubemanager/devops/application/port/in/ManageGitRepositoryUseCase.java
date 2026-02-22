package com.kubemanager.devops.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.GitProvider;
import com.kubemanager.devops.domain.model.GitRepository;

public interface ManageGitRepositoryUseCase {

    record CreateGitRepositoryCommand(
            String name,
            String url,
            GitProvider provider,
            String defaultBranch,
            Long credentialId,
            Long workspaceId
    ) {}

    GitRepository create(CreateGitRepositoryCommand command);

    GitRepository getById(Long id);

    PageResponse<GitRepository> list(PageRequest pageRequest, Long workspaceId);

    void delete(Long id);
}

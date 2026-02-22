package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.devops.application.port.in.HandleWebhookUseCase;
import com.kubemanager.devops.application.port.in.ManageGitRepositoryUseCase;
import com.kubemanager.devops.application.port.out.DevopsEventPort;
import com.kubemanager.devops.application.port.out.GitRepositoryPersistencePort;
import com.kubemanager.devops.domain.event.GitWebhookReceived;
import com.kubemanager.devops.domain.exception.DevopsErrorCode;
import com.kubemanager.devops.domain.model.GitRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class GitRepositoryService implements ManageGitRepositoryUseCase, HandleWebhookUseCase {

    private final GitRepositoryPersistencePort persistencePort;
    private final DevopsEventPort eventPort;

    @Override
    @Transactional
    public GitRepository create(CreateGitRepositoryCommand command) {
        if (persistencePort.existsByNameAndWorkspaceId(command.name(), command.workspaceId())) {
            throw new ConflictException(DevopsErrorCode.GIT_REPOSITORY_DUPLICATE);
        }

        var repository = new GitRepository(
                null,
                command.name(),
                command.url(),
                command.provider(),
                command.defaultBranch() != null ? command.defaultBranch() : "main",
                command.credentialId(),
                command.workspaceId(),
                null,
                null,
                Instant.now(),
                Instant.now()
        );

        GitRepository saved = persistencePort.save(repository);
        log.info("Git repository created: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public GitRepository getById(Long id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.GIT_REPOSITORY_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitRepository> list(PageRequest pageRequest, Long workspaceId) {
        return persistencePort.findAll(pageRequest.toSpringPageable(), workspaceId);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var repo = persistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.GIT_REPOSITORY_NOT_FOUND));
        persistencePort.deleteById(id);
        log.info("Git repository deleted: id={}, name={}", repo.id(), repo.name());
    }

    @Override
    @Transactional
    public void handle(String provider, Map<String, Object> payload, String signature) {
        String repoUrl = extractRepoUrl(payload);
        String branch = extractBranch(payload);

        eventPort.publish(new GitWebhookReceived(provider, repoUrl, branch, "push"));
        log.info("Webhook received: provider={}, repo={}, branch={}", provider, repoUrl, branch);
    }

    @SuppressWarnings("unchecked")
    private String extractRepoUrl(Map<String, Object> payload) {
        if (payload.containsKey("repository")) {
            var repo = (Map<String, Object>) payload.get("repository");
            if (repo.containsKey("clone_url")) return (String) repo.get("clone_url");
            if (repo.containsKey("html_url")) return (String) repo.get("html_url");
        }
        return "";
    }

    private String extractBranch(Map<String, Object> payload) {
        if (payload.containsKey("ref")) {
            String ref = (String) payload.get("ref");
            return ref.replace("refs/heads/", "");
        }
        return "main";
    }
}

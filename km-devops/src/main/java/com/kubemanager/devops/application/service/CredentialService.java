package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.devops.application.port.in.ManageCredentialUseCase;
import com.kubemanager.devops.application.port.out.GitCredentialPersistencePort;
import com.kubemanager.devops.domain.exception.DevopsErrorCode;
import com.kubemanager.devops.domain.model.GitCredential;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class CredentialService implements ManageCredentialUseCase {

    private final GitCredentialPersistencePort persistencePort;

    @Override
    @Transactional
    public GitCredential create(CreateCredentialCommand command) {
        if (persistencePort.existsByNameAndWorkspaceId(command.name(), command.workspaceId())) {
            throw new ConflictException(DevopsErrorCode.GIT_CREDENTIAL_DUPLICATE);
        }

        var credential = new GitCredential(
                null,
                command.name(),
                command.workspaceId(),
                command.credentialType(),
                command.data(),
                command.createdBy(),
                Instant.now(),
                Instant.now()
        );

        GitCredential saved = persistencePort.save(credential);
        log.info("Credential created: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public GitCredential getById(Long id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.GIT_CREDENTIAL_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitCredential> list(PageRequest pageRequest, Long workspaceId) {
        return persistencePort.findAll(pageRequest.toSpringPageable(), workspaceId);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var credential = persistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.GIT_CREDENTIAL_NOT_FOUND));
        persistencePort.deleteById(id);
        log.info("Credential deleted: id={}, name={}", credential.id(), credential.name());
    }
}

package com.kubemanager.workspace.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.workspace.application.port.in.CreateWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.DeleteWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.GetWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.ListWorkspacesUseCase;
import com.kubemanager.workspace.application.port.in.UpdateWorkspaceUseCase;
import com.kubemanager.workspace.application.port.out.WorkspaceEventPort;
import com.kubemanager.workspace.application.port.out.WorkspacePersistencePort;
import com.kubemanager.workspace.domain.event.WorkspaceCreated;
import com.kubemanager.workspace.domain.exception.WorkspaceErrorCode;
import com.kubemanager.workspace.domain.model.Workspace;
import com.kubemanager.workspace.domain.model.WorkspaceStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkspaceService implements CreateWorkspaceUseCase, GetWorkspaceUseCase,
        ListWorkspacesUseCase, UpdateWorkspaceUseCase, DeleteWorkspaceUseCase {

    private final WorkspacePersistencePort persistencePort;
    private final WorkspaceEventPort eventPort;

    @Override
    @Transactional
    public Workspace create(CreateWorkspaceCommand command) {
        if (persistencePort.existsByName(command.name())) {
            throw new ConflictException(WorkspaceErrorCode.WORKSPACE_NAME_DUPLICATE);
        }

        var workspace = new Workspace(
                null,
                command.name(),
                command.displayName(),
                command.description(),
                command.ownerId(),
                WorkspaceStatus.ACTIVE,
                Instant.now(),
                Instant.now(),
                null
        );

        Workspace saved = persistencePort.save(workspace);
        eventPort.publish(new WorkspaceCreated(saved.id(), saved.name()));
        log.info("Workspace created: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Workspace getById(Long id) {
        return findActiveWorkspace(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<Workspace> list(PageRequest pageRequest, Long userId) {
        return persistencePort.findAll(pageRequest.toSpringPageable(), userId);
    }

    @Override
    @Transactional
    public Workspace update(UpdateWorkspaceCommand command) {
        var workspace = findActiveWorkspace(command.id());

        var updated = new Workspace(
                workspace.id(),
                workspace.name(),
                command.displayName() != null ? command.displayName() : workspace.displayName(),
                command.description() != null ? command.description() : workspace.description(),
                workspace.ownerId(),
                workspace.status(),
                workspace.createdAt(),
                Instant.now(),
                workspace.deletedAt()
        );

        Workspace saved = persistencePort.save(updated);
        log.info("Workspace updated: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var workspace = findActiveWorkspace(id);
        persistencePort.softDelete(id);
        log.info("Workspace deleted: id={}, name={}", workspace.id(), workspace.name());
    }

    private Workspace findActiveWorkspace(Long id) {
        return persistencePort.findById(id)
                .filter(w -> !w.isDeleted())
                .orElseThrow(() -> new NotFoundException(WorkspaceErrorCode.WORKSPACE_NOT_FOUND));
    }
}

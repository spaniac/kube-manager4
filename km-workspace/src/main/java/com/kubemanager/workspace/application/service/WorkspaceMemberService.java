package com.kubemanager.workspace.application.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.workspace.application.port.in.BindNamespaceUseCase;
import com.kubemanager.workspace.application.port.in.ManageMemberUseCase;
import com.kubemanager.workspace.application.port.in.ManageQuotaUseCase;
import com.kubemanager.workspace.application.port.out.ClusterServicePort;
import com.kubemanager.workspace.application.port.out.WorkspaceEventPort;
import com.kubemanager.workspace.application.port.out.WorkspacePersistencePort;
import com.kubemanager.workspace.domain.event.NamespaceBound;
import com.kubemanager.workspace.domain.event.WorkspaceMemberAdded;
import com.kubemanager.workspace.domain.exception.WorkspaceErrorCode;
import com.kubemanager.workspace.domain.model.NamespaceBinding;
import com.kubemanager.workspace.domain.model.WorkspaceMember;
import com.kubemanager.workspace.domain.model.WorkspaceQuota;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkspaceMemberService implements ManageMemberUseCase, BindNamespaceUseCase, ManageQuotaUseCase {

    private final WorkspacePersistencePort persistencePort;
    private final WorkspaceEventPort eventPort;
    private final ClusterServicePort clusterServicePort;

    @Override
    @Transactional
    public WorkspaceMember addMember(Long workspaceId, Long userId, Long roleId) {
        if (persistencePort.findMemberByWorkspaceAndUser(workspaceId, userId).isPresent()) {
            throw new ConflictException(WorkspaceErrorCode.WORKSPACE_MEMBER_EXISTS);
        }

        var member = new WorkspaceMember(null, workspaceId, userId, roleId, Instant.now());
        WorkspaceMember saved = persistencePort.saveMember(member);
        eventPort.publish(new WorkspaceMemberAdded(workspaceId, userId));
        log.info("Member added: workspaceId={}, userId={}", workspaceId, userId);
        return saved;
    }

    @Override
    @Transactional
    public void removeMember(Long workspaceId, Long userId) {
        persistencePort.findMemberByWorkspaceAndUser(workspaceId, userId)
                .orElseThrow(() -> new NotFoundException(WorkspaceErrorCode.WORKSPACE_MEMBER_NOT_FOUND));
        persistencePort.deleteMember(workspaceId, userId);
        log.info("Member removed: workspaceId={}, userId={}", workspaceId, userId);
    }

    @Override
    @Transactional
    public WorkspaceMember changeMemberRole(Long workspaceId, Long userId, Long roleId) {
        var existing = persistencePort.findMemberByWorkspaceAndUser(workspaceId, userId)
                .orElseThrow(() -> new NotFoundException(WorkspaceErrorCode.WORKSPACE_MEMBER_NOT_FOUND));

        var updated = new WorkspaceMember(existing.id(), workspaceId, userId, roleId, existing.joinedAt());
        WorkspaceMember saved = persistencePort.saveMember(updated);
        log.info("Member role changed: workspaceId={}, userId={}, roleId={}", workspaceId, userId, roleId);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkspaceMember> listMembers(Long workspaceId) {
        return persistencePort.findMembersByWorkspace(workspaceId);
    }

    @Override
    @Transactional
    public NamespaceBinding bind(Long workspaceId, Long clusterId, String namespace) {
        if (!clusterServicePort.clusterExists(clusterId)) {
            throw new KmException(WorkspaceErrorCode.WORKSPACE_NOT_FOUND);
        }
        if (persistencePort.existsBinding(clusterId, namespace)) {
            throw new ConflictException(WorkspaceErrorCode.NAMESPACE_ALREADY_BOUND);
        }

        var binding = new NamespaceBinding(null, workspaceId, clusterId, namespace, true, Instant.now());
        NamespaceBinding saved = persistencePort.saveBinding(binding);
        eventPort.publish(new NamespaceBound(workspaceId, clusterId, namespace));
        log.info("Namespace bound: workspaceId={}, clusterId={}, namespace={}", workspaceId, clusterId, namespace);
        return saved;
    }

    @Override
    @Transactional
    public void unbind(Long bindingId) {
        persistencePort.findBindingById(bindingId)
                .orElseThrow(() -> new NotFoundException(WorkspaceErrorCode.WORKSPACE_NOT_FOUND));
        persistencePort.deleteBinding(bindingId);
        log.info("Namespace unbound: bindingId={}", bindingId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NamespaceBinding> listBindings(Long workspaceId) {
        return persistencePort.findBindingsByWorkspace(workspaceId);
    }

    @Override
    @Transactional
    public WorkspaceQuota setQuota(Long workspaceId, WorkspaceQuota quota) {
        var existing = persistencePort.findQuotaByWorkspace(workspaceId);
        WorkspaceQuota toSave;
        if (existing.isPresent()) {
            toSave = new WorkspaceQuota(
                    existing.get().id(), workspaceId,
                    quota.cpuLimit(), quota.memoryLimit(), quota.podLimit(),
                    quota.namespaceLimit(), quota.storageLimit(),
                    existing.get().createdAt(), Instant.now()
            );
        } else {
            toSave = new WorkspaceQuota(
                    null, workspaceId,
                    quota.cpuLimit(), quota.memoryLimit(), quota.podLimit(),
                    quota.namespaceLimit(), quota.storageLimit(),
                    Instant.now(), Instant.now()
            );
        }
        WorkspaceQuota saved = persistencePort.saveQuota(toSave);
        log.info("Quota set: workspaceId={}", workspaceId);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public WorkspaceQuota getQuota(Long workspaceId) {
        return persistencePort.findQuotaByWorkspace(workspaceId)
                .orElse(new WorkspaceQuota(
                        null, workspaceId,
                        null, null, null, 0, null,
                        null, null
                ));
    }
}

package com.kubemanager.workspace.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.workspace.domain.model.NamespaceBinding;
import com.kubemanager.workspace.domain.model.Workspace;
import com.kubemanager.workspace.domain.model.WorkspaceMember;
import com.kubemanager.workspace.domain.model.WorkspaceQuota;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface WorkspacePersistencePort {

    // Workspace
    Workspace save(Workspace workspace);
    Optional<Workspace> findById(Long id);
    PageResponse<Workspace> findAll(Pageable pageable, Long userId);
    boolean existsByName(String name);
    void softDelete(Long id);

    // WorkspaceMember
    WorkspaceMember saveMember(WorkspaceMember member);
    Optional<WorkspaceMember> findMemberByWorkspaceAndUser(Long workspaceId, Long userId);
    List<WorkspaceMember> findMembersByWorkspace(Long workspaceId);
    void deleteMember(Long workspaceId, Long userId);

    // NamespaceBinding
    NamespaceBinding saveBinding(NamespaceBinding binding);
    Optional<NamespaceBinding> findBindingById(Long bindingId);
    boolean existsBinding(Long clusterId, String namespace);
    List<NamespaceBinding> findBindingsByWorkspace(Long workspaceId);
    void deleteBinding(Long bindingId);

    // WorkspaceQuota
    WorkspaceQuota saveQuota(WorkspaceQuota quota);
    Optional<WorkspaceQuota> findQuotaByWorkspace(Long workspaceId);
}

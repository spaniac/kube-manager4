package com.kubemanager.workspace.adapter.out.persistence.adapter;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.workspace.adapter.out.persistence.mapper.PersistenceMapper;
import com.kubemanager.workspace.adapter.out.persistence.repository.NamespaceBindingJpaRepository;
import com.kubemanager.workspace.adapter.out.persistence.repository.WorkspaceJpaRepository;
import com.kubemanager.workspace.adapter.out.persistence.repository.WorkspaceMemberJpaRepository;
import com.kubemanager.workspace.adapter.out.persistence.repository.WorkspaceQuotaJpaRepository;
import com.kubemanager.workspace.application.port.out.WorkspacePersistencePort;
import com.kubemanager.workspace.domain.model.NamespaceBinding;
import com.kubemanager.workspace.domain.model.Workspace;
import com.kubemanager.workspace.domain.model.WorkspaceMember;
import com.kubemanager.workspace.domain.model.WorkspaceQuota;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class WorkspacePersistenceAdapter implements WorkspacePersistencePort {

    private final WorkspaceJpaRepository workspaceRepository;
    private final WorkspaceMemberJpaRepository memberRepository;
    private final NamespaceBindingJpaRepository bindingRepository;
    private final WorkspaceQuotaJpaRepository quotaRepository;
    private final PersistenceMapper mapper;

    @Override
    public Workspace save(Workspace workspace) {
        var entity = mapper.toEntity(workspace);
        var saved = workspaceRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Workspace> findById(Long id) {
        return workspaceRepository.findActiveById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<Workspace> findAll(Pageable pageable, Long userId) {
        Page<Workspace> page = workspaceRepository.findAllActive(pageable)
                .map(mapper::toDomain);
        return PageResponse.from(page);
    }

    @Override
    public boolean existsByName(String name) {
        return workspaceRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public void softDelete(Long id) {
        workspaceRepository.softDelete(id, Instant.now());
    }

    @Override
    public WorkspaceMember saveMember(WorkspaceMember member) {
        var entity = mapper.toEntity(member);
        var saved = memberRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<WorkspaceMember> findMemberByWorkspaceAndUser(Long workspaceId, Long userId) {
        return memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .map(mapper::toDomain);
    }

    @Override
    public List<WorkspaceMember> findMembersByWorkspace(Long workspaceId) {
        return memberRepository.findByWorkspaceId(workspaceId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteMember(Long workspaceId, Long userId) {
        memberRepository.deleteByWorkspaceIdAndUserId(workspaceId, userId);
    }

    @Override
    public NamespaceBinding saveBinding(NamespaceBinding binding) {
        var entity = mapper.toEntity(binding);
        var saved = bindingRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<NamespaceBinding> findBindingById(Long bindingId) {
        return bindingRepository.findById(bindingId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsBinding(Long clusterId, String namespace) {
        return bindingRepository.existsByClusterIdAndNamespace(clusterId, namespace);
    }

    @Override
    public List<NamespaceBinding> findBindingsByWorkspace(Long workspaceId) {
        return bindingRepository.findByWorkspaceId(workspaceId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteBinding(Long bindingId) {
        bindingRepository.deleteById(bindingId);
    }

    @Override
    public WorkspaceQuota saveQuota(WorkspaceQuota quota) {
        var entity = mapper.toEntity(quota);
        var saved = quotaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<WorkspaceQuota> findQuotaByWorkspace(Long workspaceId) {
        return quotaRepository.findByWorkspaceId(workspaceId)
                .map(mapper::toDomain);
    }
}

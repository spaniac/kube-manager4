package com.kubemanager.workspace.application.port.in;

import com.kubemanager.workspace.domain.model.NamespaceBinding;

import java.util.List;

public interface BindNamespaceUseCase {

    NamespaceBinding bind(Long workspaceId, Long clusterId, String namespace);

    void unbind(Long bindingId);

    List<NamespaceBinding> listBindings(Long workspaceId);
}

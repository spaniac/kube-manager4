package com.kubemanager.cluster.application.port.in;

import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;

public interface ListClustersUseCase {

    PageResponse<Cluster> list(PageRequest pageRequest, ClusterStatus status,
                               ClusterType type, String labelKey, String labelValue);
}

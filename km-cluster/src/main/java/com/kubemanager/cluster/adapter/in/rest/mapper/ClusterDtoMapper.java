package com.kubemanager.cluster.adapter.in.rest.mapper;

import com.kubemanager.cluster.adapter.in.rest.dto.ClusterResponse;
import com.kubemanager.cluster.adapter.in.rest.dto.ClusterSummaryResponse;
import com.kubemanager.cluster.adapter.in.rest.dto.NodeResponse;
import com.kubemanager.cluster.adapter.in.rest.dto.RegisterClusterRequest;
import com.kubemanager.cluster.application.port.in.GetClusterSummaryUseCase;
import com.kubemanager.cluster.application.port.in.RegisterClusterUseCase;
import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.Node;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface ClusterDtoMapper {

    @Mapping(target = "kubeconfig", source = "kubeconfig")
    RegisterClusterUseCase.RegisterClusterCommand toCommand(RegisterClusterRequest request);

    default ClusterResponse toResponse(Cluster cluster) {
        if (cluster == null) {
            return null;
        }

        Map<String, String> labelsMap = new LinkedHashMap<>();
        if (cluster.labels() != null) {
            cluster.labels().forEach(entry -> labelsMap.put(entry.getKey(), entry.getValue()));
        }

        return new ClusterResponse(
                cluster.id(),
                cluster.name(),
                cluster.displayName(),
                cluster.description(),
                cluster.type(),
                cluster.connectionType(),
                cluster.apiServerUrl(),
                cluster.status(),
                cluster.version(),
                cluster.nodeCount(),
                cluster.lastHeartbeatAt(),
                labelsMap,
                cluster.createdBy(),
                cluster.createdAt(),
                cluster.updatedAt()
        );
    }

    default List<ClusterResponse> toResponseList(List<Cluster> clusters) {
        return clusters.stream().map(this::toResponse).toList();
    }

    NodeResponse toNodeResponse(Node node);

    default List<NodeResponse> toNodeResponseList(List<Node> nodes) {
        return nodes.stream().map(this::toNodeResponse).toList();
    }

    default ClusterSummaryResponse toSummaryResponse(GetClusterSummaryUseCase.ClusterSummary summary) {
        return new ClusterSummaryResponse(
                summary.totalClusters(),
                summary.connectedClusters(),
                summary.totalNodes(),
                summary.totalPods(),
                summary.runningPods(),
                summary.cpuUsagePercent(),
                summary.memoryUsagePercent(),
                summary.countByStatus()
        );
    }
}

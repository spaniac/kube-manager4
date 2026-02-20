package com.kubemanager.cluster.adapter.in.rest;

import com.kubemanager.cluster.adapter.in.rest.dto.NodeResponse;
import com.kubemanager.cluster.adapter.in.rest.mapper.ClusterDtoMapper;
import com.kubemanager.cluster.application.port.in.ListNodesUseCase;
import com.kubemanager.common.core.dto.ApiResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clusters/{clusterId}/nodes")
@RequiredArgsConstructor
public class NodeController {

    private final ListNodesUseCase listNodesUseCase;
    private final ClusterDtoMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NodeResponse>>> listNodes(
            @PathVariable Long clusterId) {

        var nodes = listNodesUseCase.listNodes(clusterId);
        var response = mapper.toNodeResponseList(nodes);
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @GetMapping("/{nodeName}")
    public ResponseEntity<ApiResponse<NodeResponse>> getNode(
            @PathVariable Long clusterId,
            @PathVariable String nodeName) {

        var node = listNodesUseCase.getNode(clusterId, nodeName);
        var response = mapper.toNodeResponse(node);
        return ResponseEntity.ok(ApiResponse.of(response));
    }
}

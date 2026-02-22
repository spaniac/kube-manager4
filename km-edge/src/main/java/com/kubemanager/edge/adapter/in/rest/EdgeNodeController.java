package com.kubemanager.edge.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.edge.adapter.in.rest.dto.EdgeNodeDetailResponse;
import com.kubemanager.edge.adapter.in.rest.dto.EdgeNodeResponse;
import com.kubemanager.edge.adapter.in.rest.dto.OnboardRequest;
import com.kubemanager.edge.adapter.in.rest.dto.OnboardResponse;
import com.kubemanager.edge.adapter.in.rest.mapper.EdgeRestMapper;
import com.kubemanager.edge.application.port.in.GetEdgeNodeDetailUseCase;
import com.kubemanager.edge.application.port.in.ListEdgeNodesUseCase;
import com.kubemanager.edge.application.port.in.OnboardEdgeNodeUseCase;
import com.kubemanager.edge.application.port.in.RemoveEdgeNodeUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/edge/nodes")
@RequiredArgsConstructor
public class EdgeNodeController {

    private final ListEdgeNodesUseCase listEdgeNodesUseCase;
    private final GetEdgeNodeDetailUseCase getEdgeNodeDetailUseCase;
    private final OnboardEdgeNodeUseCase onboardEdgeNodeUseCase;
    private final RemoveEdgeNodeUseCase removeEdgeNodeUseCase;
    private final EdgeRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<EdgeNodeResponse>>> listEdgeNodes(
            @RequestParam Long clusterId) {

        var nodes = listEdgeNodesUseCase.listEdgeNodes(clusterId);
        var response = nodes.stream().map(mapper::toNodeResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @GetMapping("/{nodeName}")
    public ResponseEntity<ApiResponse<EdgeNodeDetailResponse>> getEdgeNode(
            @PathVariable String nodeName,
            @RequestParam Long clusterId) {

        var node = getEdgeNodeDetailUseCase.getEdgeNodeDetail(clusterId, nodeName);
        return ResponseEntity.ok(ApiResponse.of(mapper.toNodeDetailResponse(node)));
    }

    @PostMapping("/onboard")
    public ResponseEntity<ApiResponse<OnboardResponse>> onboard(
            @Valid @RequestBody OnboardRequest request) {

        var command = new OnboardEdgeNodeUseCase.OnboardCommand(
                request.clusterId(),
                request.nodeName(),
                request.region(),
                request.location(),
                request.labels()
        );
        var result = onboardEdgeNodeUseCase.onboard(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toOnboardResponse(result)));
    }

    @DeleteMapping("/{nodeName}")
    public ResponseEntity<Void> removeEdgeNode(
            @PathVariable String nodeName,
            @RequestParam Long clusterId) {

        removeEdgeNodeUseCase.removeEdgeNode(clusterId, nodeName);
        return ResponseEntity.noContent().build();
    }
}

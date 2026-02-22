package com.kubemanager.edge.application.service;

import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.edge.application.port.in.OnboardEdgeNodeUseCase;
import com.kubemanager.edge.application.port.out.CloudCorePort;
import com.kubemanager.edge.application.port.out.EdgeEventPort;
import com.kubemanager.edge.application.port.out.EdgeNodePersistencePort;
import com.kubemanager.edge.application.port.out.KubernetesNodePort;
import com.kubemanager.edge.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EdgeNodeServiceTest {

    @Mock private KubernetesNodePort kubernetesNodePort;
    @Mock private EdgeNodePersistencePort edgeNodePersistencePort;
    @Mock private CloudCorePort cloudCorePort;
    @Mock private EdgeEventPort edgeEventPort;

    @InjectMocks
    private EdgeNodeService edgeNodeService;

    @Test
    void listEdgeNodes_shouldReturnNodeList() {
        var node = TestFixtures.anEdgeNode();
        when(kubernetesNodePort.listEdgeNodes(1L)).thenReturn(List.of(node));
        when(edgeNodePersistencePort.findByClusterIdAndNodeName(1L, "edge-node-01"))
                .thenReturn(Optional.empty());

        var result = edgeNodeService.listEdgeNodes(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("edge-node-01");
    }

    @Test
    void getEdgeNodeDetail_shouldReturnNode_whenExists() {
        var node = TestFixtures.anEdgeNode();
        when(kubernetesNodePort.getEdgeNode(1L, "edge-node-01")).thenReturn(Optional.of(node));
        when(edgeNodePersistencePort.findByClusterIdAndNodeName(1L, "edge-node-01"))
                .thenReturn(Optional.of(TestFixtures.anEdgeNodeMetadata()));

        var result = edgeNodeService.getEdgeNodeDetail(1L, "edge-node-01");

        assertThat(result.name()).isEqualTo("edge-node-01");
        assertThat(result.metadata()).isNotNull();
    }

    @Test
    void getEdgeNodeDetail_shouldThrowNotFound_whenNotExists() {
        when(kubernetesNodePort.getEdgeNode(1L, "nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> edgeNodeService.getEdgeNodeDetail(1L, "nonexistent"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void onboard_shouldCreateTokenAndMetadata() {
        var token = new CloudCorePort.OnboardingToken(
                "test-token", Instant.now().plusSeconds(3600), "10.0.0.1:10000");
        when(cloudCorePort.generateToken(1L)).thenReturn(token);
        when(edgeNodePersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new OnboardEdgeNodeUseCase.OnboardCommand(
                1L, "edge-node-new", "us-west-1", "zone-a", Map.of());

        var result = edgeNodeService.onboard(command);

        assertThat(result.token()).isEqualTo("test-token");
        assertThat(result.nodeName()).isEqualTo("edge-node-new");
        assertThat(result.installCommand()).contains("keadm join");
        verify(edgeNodePersistencePort).save(any());
        verify(edgeEventPort).publish(any());
    }

    @Test
    void onboard_shouldGenerateNodeName_whenNotProvided() {
        var token = new CloudCorePort.OnboardingToken(
                "test-token", Instant.now().plusSeconds(3600), "10.0.0.1:10000");
        when(cloudCorePort.generateToken(1L)).thenReturn(token);
        when(edgeNodePersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new OnboardEdgeNodeUseCase.OnboardCommand(
                1L, null, "us-west-1", null, null);

        var result = edgeNodeService.onboard(command);

        assertThat(result.nodeName()).startsWith("edge-node-");
    }

    @Test
    void removeEdgeNode_shouldDeleteNodeAndMetadata() {
        var node = TestFixtures.anEdgeNode();
        when(kubernetesNodePort.getEdgeNode(1L, "edge-node-01")).thenReturn(Optional.of(node));

        edgeNodeService.removeEdgeNode(1L, "edge-node-01");

        verify(kubernetesNodePort).deleteNode(1L, "edge-node-01");
        verify(edgeNodePersistencePort).deleteByClusterIdAndNodeName(1L, "edge-node-01");
        verify(edgeEventPort).publish(any());
    }

    @Test
    void removeEdgeNode_shouldThrowNotFound_whenNotExists() {
        when(kubernetesNodePort.getEdgeNode(1L, "nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> edgeNodeService.removeEdgeNode(1L, "nonexistent"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getStatus_shouldReturnCloudStreamStatus() {
        var csStatus = new CloudCorePort.CloudStreamStatus(true, "10.0.0.1:10000", 3, 5);
        when(cloudCorePort.getCloudStreamStatus(1L)).thenReturn(csStatus);

        var result = edgeNodeService.getStatus(1L);

        assertThat(result.connected()).isTrue();
        assertThat(result.connectedNodes()).isEqualTo(3);
        assertThat(result.totalNodes()).isEqualTo(5);
    }
}

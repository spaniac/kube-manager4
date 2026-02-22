package com.kubemanager.resource.application.service;

import com.kubemanager.resource.application.port.in.CreateResourceUseCase;
import com.kubemanager.resource.application.port.in.DeleteResourceUseCase;
import com.kubemanager.resource.application.port.in.GetResourceUseCase;
import com.kubemanager.resource.application.port.in.ListResourcesUseCase;
import com.kubemanager.resource.application.port.in.ScaleResourceUseCase;
import com.kubemanager.resource.application.port.in.UpdateResourceUseCase;
import com.kubemanager.resource.application.port.out.ClusterClientPort;
import com.kubemanager.resource.application.port.out.KubernetesResourcePort;
import com.kubemanager.resource.application.port.out.ResourceEventPort;
import com.kubemanager.resource.support.TestFixtures;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("ResourceService 단위 테스트")
class ResourceServiceTest {

    @Mock private ClusterClientPort clusterClientPort;
    @Mock private KubernetesResourcePort kubernetesResourcePort;
    @Mock private ResourceEventPort resourceEventPort;
    @Mock private KubernetesClient mockClient;

    @InjectMocks
    private ResourceService resourceService;

    @Test
    @DisplayName("listResources 호출 시 클러스터 클라이언트를 통해 리소스 목록을 반환한다")
    void should_return_resources_when_listResources_called() {
        var command = new ListResourcesUseCase.ListResourcesCommand(
                "cluster-1", "default", "deployments", null, null);
        var deployment = TestFixtures.deployment();
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesResourcePort.listResources(eq(mockClient), eq("default"), eq("deployments"),
                isNull(), isNull()))
                .willReturn(List.of(deployment));

        var result = resourceService.listResources(command);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).kind()).isEqualTo("Deployment");
    }

    @Test
    @DisplayName("getResource 호출 시 단일 리소스를 반환한다")
    void should_return_resource_when_getResource_called() {
        var command = new GetResourceUseCase.GetResourceCommand(
                "cluster-1", "default", "deployments", "my-deployment");
        var deployment = TestFixtures.deployment();
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesResourcePort.getResource(mockClient, "default", "deployments", "my-deployment"))
                .willReturn(deployment);

        var result = resourceService.getResource(command);

        assertThat(result.metadata().name()).isEqualTo("my-deployment");
    }

    @Test
    @DisplayName("createResource 호출 시 이벤트가 발행된다")
    void should_publish_event_when_createResource_called() {
        var manifest = Map.<String, Object>of("kind", "Deployment");
        var command = new CreateResourceUseCase.CreateResourceCommand(
                "cluster-1", "default", "deployments", manifest);
        var created = TestFixtures.deployment();
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesResourcePort.createResource(mockClient, "default", "deployments", manifest))
                .willReturn(created);

        var result = resourceService.createResource(command);

        assertThat(result).isNotNull();
        then(resourceEventPort).should().publish(any());
    }

    @Test
    @DisplayName("updateResource 호출 시 업데이트 이벤트가 발행된다")
    void should_publish_event_when_updateResource_called() {
        var manifest = Map.<String, Object>of("kind", "Deployment");
        var command = new UpdateResourceUseCase.UpdateResourceCommand(
                "cluster-1", "default", "deployments", "my-deployment", manifest);
        var updated = TestFixtures.deployment();
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesResourcePort.updateResource(mockClient, "default", "deployments",
                "my-deployment", manifest)).willReturn(updated);

        var result = resourceService.updateResource(command);

        assertThat(result).isNotNull();
        then(resourceEventPort).should().publish(any());
    }

    @Test
    @DisplayName("deleteResource 호출 시 삭제 이벤트가 발행된다")
    void should_publish_event_when_deleteResource_called() {
        var command = new DeleteResourceUseCase.DeleteResourceCommand(
                "cluster-1", "default", "deployments", "my-deployment");
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);

        resourceService.deleteResource(command);

        then(kubernetesResourcePort).should().deleteResource(
                mockClient, "default", "deployments", "my-deployment");
        then(resourceEventPort).should().publish(any());
    }

    @Test
    @DisplayName("scale 호출 시 업데이트 이벤트가 발행된다")
    void should_publish_event_when_scale_called() {
        var command = new ScaleResourceUseCase.ScaleCommand(
                "cluster-1", "default", "deployments", "my-deployment", 5);
        var scaled = TestFixtures.deployment();
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesResourcePort.scale(mockClient, "default", "deployments", "my-deployment", 5))
                .willReturn(scaled);

        var result = resourceService.scale(command);

        assertThat(result).isNotNull();
        then(resourceEventPort).should().publish(any());
    }

    @Test
    @DisplayName("listNamespaces 호출 시 네임스페이스 목록을 반환한다")
    void should_return_namespaces_when_listNamespaces_called() {
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesResourcePort.listNamespaces(mockClient))
                .willReturn(List.of(TestFixtures.defaultK8sResource()));

        var result = resourceService.listNamespaces("cluster-1");

        assertThat(result).isNotEmpty();
    }
}

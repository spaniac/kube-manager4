package com.kubemanager.resource.domain;

import com.kubemanager.resource.domain.model.K8sMetadata;
import com.kubemanager.resource.domain.model.K8sResource;
import com.kubemanager.resource.support.TestFixtures;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("K8sResource 도메인 모델 테스트")
class K8sResourceTest {

    @Test
    @DisplayName("deployment 리소스는 apps/v1 apiVersion과 Deployment kind를 가진다")
    void deployment_has_correct_apiVersion_and_kind() {
        var deployment = TestFixtures.deployment();
        assertThat(deployment.apiVersion()).isEqualTo("apps/v1");
        assertThat(deployment.kind()).isEqualTo("Deployment");
    }

    @Test
    @DisplayName("pod 리소스는 v1 apiVersion과 Pod kind를 가진다")
    void pod_has_correct_apiVersion_and_kind() {
        var pod = TestFixtures.pod();
        assertThat(pod.apiVersion()).isEqualTo("v1");
        assertThat(pod.kind()).isEqualTo("Pod");
    }

    @Test
    @DisplayName("K8sMetadata는 name, namespace, uid를 포함한다")
    void metadata_contains_name_namespace_uid() {
        var metadata = TestFixtures.defaultMetadata();
        assertThat(metadata.name()).isEqualTo("test-resource");
        assertThat(metadata.namespace()).isEqualTo("default");
        assertThat(metadata.uid()).isEqualTo("uid-123");
    }

    @Test
    @DisplayName("K8sMetadata labels 맵은 null이 아니다")
    void metadata_labels_not_null() {
        var metadata = new K8sMetadata(
                "my-resource", "default", "uid-1", "1",
                Instant.now(), Map.of("app", "test"), Map.of());
        assertThat(metadata.labels()).isNotNull();
        assertThat(metadata.labels()).containsKey("app");
    }

    @Test
    @DisplayName("K8sResource spec과 status는 비어있을 수 있다")
    void resource_spec_and_status_can_be_empty() {
        var resource = new K8sResource(
                "v1", "ConfigMap",
                TestFixtures.defaultMetadata(),
                Map.of(), Map.of(), Map.of());
        assertThat(resource.spec()).isEmpty();
        assertThat(resource.status()).isEmpty();
    }

    @Test
    @DisplayName("service 리소스는 v1 apiVersion과 Service kind를 가진다")
    void service_has_correct_apiVersion_and_kind() {
        var svc = TestFixtures.service();
        assertThat(svc.apiVersion()).isEqualTo("v1");
        assertThat(svc.kind()).isEqualTo("Service");
        assertThat(svc.metadata().name()).isEqualTo("my-service");
    }
}

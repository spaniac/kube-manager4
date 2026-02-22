package com.kubemanager.resource.domain.model;

import com.kubemanager.resource.support.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("K8sResource 도메인 모델 단위 테스트")
class K8sResourceTest {

    @Test
    @DisplayName("K8sResource 레코드를 생성하고 필드에 접근할 수 있다")
    void should_create_k8s_resource_and_access_fields() {
        K8sResource resource = TestFixtures.deployment();

        assertThat(resource.apiVersion()).isEqualTo("apps/v1");
        assertThat(resource.kind()).isEqualTo("Deployment");
        assertThat(resource.metadata()).isNotNull();
        assertThat(resource.spec()).isNotNull();
        assertThat(resource.status()).isNotNull();
        assertThat(resource.raw()).isNotNull();
    }

    @Test
    @DisplayName("K8sMetadata의 모든 필드에 접근할 수 있다")
    void should_access_all_metadata_fields() {
        K8sMetadata metadata = TestFixtures.defaultMetadata();

        assertThat(metadata.name()).isEqualTo("test-resource");
        assertThat(metadata.namespace()).isEqualTo("default");
        assertThat(metadata.uid()).isEqualTo("uid-123");
        assertThat(metadata.resourceVersion()).isEqualTo("12345");
        assertThat(metadata.creationTimestamp()).isNotNull();
        assertThat(metadata.labels()).containsEntry("app", "test");
        assertThat(metadata.annotations()).isNotNull();
    }

    @Test
    @DisplayName("Deployment 리소스는 apps/v1 apiVersion을 가진다")
    void should_have_correct_apiVersion_for_deployment() {
        K8sResource deployment = TestFixtures.deployment();

        assertThat(deployment.apiVersion()).isEqualTo("apps/v1");
        assertThat(deployment.kind()).isEqualTo("Deployment");
        assertThat(deployment.metadata().name()).isEqualTo("my-deployment");
        assertThat(deployment.metadata().namespace()).isEqualTo("default");
    }

    @Test
    @DisplayName("Pod 리소스는 v1 apiVersion을 가진다")
    void should_have_correct_apiVersion_for_pod() {
        K8sResource pod = TestFixtures.pod();

        assertThat(pod.apiVersion()).isEqualTo("v1");
        assertThat(pod.kind()).isEqualTo("Pod");
        assertThat(pod.metadata().name()).isEqualTo("my-pod");
    }

    @Test
    @DisplayName("Service 리소스는 v1 apiVersion을 가진다")
    void should_have_correct_apiVersion_for_service() {
        K8sResource service = TestFixtures.service();

        assertThat(service.apiVersion()).isEqualTo("v1");
        assertThat(service.kind()).isEqualTo("Service");
        assertThat(service.metadata().name()).isEqualTo("my-service");
    }

    @Test
    @DisplayName("spec과 status가 비어있는 리소스를 생성할 수 있다")
    void should_create_resource_with_empty_spec_and_status() {
        K8sResource resource = new K8sResource(
                "v1", "ConfigMap",
                new K8sMetadata("my-config", "default", "uid-1", "1",
                        Instant.now(), Map.of(), Map.of()),
                Map.of(), Map.of(), Map.of()
        );

        assertThat(resource.spec()).isEmpty();
        assertThat(resource.status()).isEmpty();
    }

    @Test
    @DisplayName("labels와 annotations에 접근할 수 있다")
    void should_access_labels_and_annotations() {
        K8sMetadata metadata = new K8sMetadata(
                "resource", "ns", "uid", "1",
                Instant.now(),
                Map.of("app", "myapp", "env", "prod"),
                Map.of("kubectl.kubernetes.io/last-applied-configuration", "{}")
        );

        assertThat(metadata.labels()).hasSize(2);
        assertThat(metadata.labels()).containsEntry("app", "myapp");
        assertThat(metadata.annotations()).containsKey("kubectl.kubernetes.io/last-applied-configuration");
    }
}

package com.kubemanager.resource.domain.model;

import com.kubemanager.resource.support.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Resource 도메인 모델 단위 테스트")
class ResourceDomainTest {

    @Test
    @DisplayName("K8sResource 레코드를 생성하고 필드에 접근할 수 있다")
    void should_create_k8s_resource_and_access_fields() {
        K8sResource resource = TestFixtures.deployment();

        assertThat(resource.apiVersion()).isEqualTo("apps/v1");
        assertThat(resource.kind()).isEqualTo("Deployment");
        assertThat(resource.metadata()).isNotNull();
        assertThat(resource.metadata().name()).isEqualTo("my-deployment");
        assertThat(resource.metadata().namespace()).isEqualTo("default");
    }

    @Test
    @DisplayName("K8sMetadata 레코드를 생성하고 필드에 접근할 수 있다")
    void should_create_k8s_metadata_and_access_fields() {
        K8sMetadata metadata = TestFixtures.defaultMetadata();

        assertThat(metadata.name()).isEqualTo("test-resource");
        assertThat(metadata.namespace()).isEqualTo("default");
        assertThat(metadata.uid()).isEqualTo("uid-123");
        assertThat(metadata.resourceVersion()).isEqualTo("12345");
        assertThat(metadata.labels()).containsEntry("app", "test");
        assertThat(metadata.creationTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("AccessReviewResult 레코드를 생성하고 필드에 접근할 수 있다")
    void should_create_access_review_result_and_access_fields() {
        AccessReviewResult allowed = TestFixtures.accessReviewAllowed();
        AccessReviewResult denied = TestFixtures.accessReviewDenied();

        assertThat(allowed.allowed()).isTrue();
        assertThat(allowed.reason()).isNull();
        assertThat(denied.allowed()).isFalse();
        assertThat(denied.reason()).isNotBlank();
    }

    @Test
    @DisplayName("WatchEvent 레코드를 생성하고 필드에 접근할 수 있다")
    void should_create_watch_event_and_access_fields() {
        WatchEvent event = TestFixtures.watchEvent();

        assertThat(event.type()).isEqualTo(WatchEventType.ADDED);
        assertThat(event.resource()).isNotNull();
        assertThat(event.resourceVersion()).isEqualTo("12345");
    }

    @Test
    @DisplayName("다양한 WatchEventType을 가진 WatchEvent를 생성할 수 있다")
    void should_create_watch_events_with_different_types() {
        K8sResource resource = TestFixtures.defaultK8sResource();

        WatchEvent added = new WatchEvent(WatchEventType.ADDED, resource, "1");
        WatchEvent modified = new WatchEvent(WatchEventType.MODIFIED, resource, "2");
        WatchEvent deleted = new WatchEvent(WatchEventType.DELETED, resource, "3");
        WatchEvent error = new WatchEvent(WatchEventType.ERROR, resource, "4");

        assertThat(added.type()).isEqualTo(WatchEventType.ADDED);
        assertThat(modified.type()).isEqualTo(WatchEventType.MODIFIED);
        assertThat(deleted.type()).isEqualTo(WatchEventType.DELETED);
        assertThat(error.type()).isEqualTo(WatchEventType.ERROR);
    }

    @Test
    @DisplayName("Pod K8sResource를 생성하고 필드에 접근할 수 있다")
    void should_create_pod_resource_and_access_fields() {
        K8sResource pod = TestFixtures.pod();

        assertThat(pod.kind()).isEqualTo("Pod");
        assertThat(pod.apiVersion()).isEqualTo("v1");
        assertThat(pod.metadata().name()).isEqualTo("my-pod");
    }

    @Test
    @DisplayName("Service K8sResource를 생성하고 필드에 접근할 수 있다")
    void should_create_service_resource_and_access_fields() {
        K8sResource service = TestFixtures.service();

        assertThat(service.kind()).isEqualTo("Service");
        assertThat(service.apiVersion()).isEqualTo("v1");
        assertThat(service.metadata().name()).isEqualTo("my-service");
    }
}

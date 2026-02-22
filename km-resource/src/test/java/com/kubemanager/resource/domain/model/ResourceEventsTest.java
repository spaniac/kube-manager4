package com.kubemanager.resource.domain.model;

import com.kubemanager.resource.domain.event.ResourceCreated;
import com.kubemanager.resource.domain.event.ResourceDeleted;
import com.kubemanager.resource.domain.event.ResourceUpdated;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Resource 도메인 이벤트 단위 테스트")
class ResourceEventsTest {

    @Test
    @DisplayName("ResourceCreated 이벤트를 생성할 수 있다")
    void should_create_resource_created_event() {
        ResourceCreated event = new ResourceCreated("cluster-1", "default", "deployments", "my-app");

        assertThat(event.getClusterId()).isEqualTo("cluster-1");
        assertThat(event.getNamespace()).isEqualTo("default");
        assertThat(event.getResourceType()).isEqualTo("deployments");
        assertThat(event.getResourceName()).isEqualTo("my-app");
        assertThat(event.getEventType()).isEqualTo("RESOURCE_CREATED");
        assertThat(event.getEventId()).isNotNull();
        assertThatCode(() -> UUID.fromString(event.getEventId())).doesNotThrowAnyException();
        assertThat(event.getOccurredAt()).isNotNull();
    }

    @Test
    @DisplayName("ResourceUpdated 이벤트를 생성할 수 있다")
    void should_create_resource_updated_event() {
        ResourceUpdated event = new ResourceUpdated("cluster-2", "kube-system", "configmaps", "my-config");

        assertThat(event.getClusterId()).isEqualTo("cluster-2");
        assertThat(event.getNamespace()).isEqualTo("kube-system");
        assertThat(event.getResourceType()).isEqualTo("configmaps");
        assertThat(event.getResourceName()).isEqualTo("my-config");
        assertThat(event.getEventType()).isEqualTo("RESOURCE_UPDATED");
    }

    @Test
    @DisplayName("ResourceDeleted 이벤트를 생성할 수 있다")
    void should_create_resource_deleted_event() {
        ResourceDeleted event = new ResourceDeleted("cluster-3", "production", "pods", "crashed-pod");

        assertThat(event.getClusterId()).isEqualTo("cluster-3");
        assertThat(event.getNamespace()).isEqualTo("production");
        assertThat(event.getResourceType()).isEqualTo("pods");
        assertThat(event.getResourceName()).isEqualTo("crashed-pod");
        assertThat(event.getEventType()).isEqualTo("RESOURCE_DELETED");
    }

    @Test
    @DisplayName("각 이벤트는 고유한 eventId를 가진다")
    void should_have_unique_event_ids() {
        ResourceCreated event1 = new ResourceCreated("c1", "ns", "pods", "pod-1");
        ResourceCreated event2 = new ResourceCreated("c1", "ns", "pods", "pod-1");

        assertThat(event1.getEventId()).isNotEqualTo(event2.getEventId());
    }

    @Test
    @DisplayName("namespace가 null인 클러스터 스코프 이벤트도 생성할 수 있다")
    void should_create_event_with_null_namespace() {
        ResourceCreated event = new ResourceCreated("cluster-1", null, "namespaces", "new-ns");

        assertThat(event.getNamespace()).isNull();
        assertThat(event.getResourceType()).isEqualTo("namespaces");
    }
}

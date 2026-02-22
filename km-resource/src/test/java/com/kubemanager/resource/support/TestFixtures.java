package com.kubemanager.resource.support;

import com.kubemanager.resource.domain.model.AccessReviewResult;
import com.kubemanager.resource.domain.model.K8sMetadata;
import com.kubemanager.resource.domain.model.K8sResource;
import com.kubemanager.resource.domain.model.WatchEvent;
import com.kubemanager.resource.domain.model.WatchEventType;

import java.time.Instant;
import java.util.Map;

public final class TestFixtures {

    private TestFixtures() {}

    public static K8sMetadata defaultMetadata() {
        return new K8sMetadata(
                "test-resource", "default", "uid-123", "12345",
                Instant.now().minusSeconds(3600),
                Map.of("app", "test"), Map.of()
        );
    }

    public static K8sResource defaultK8sResource() {
        return new K8sResource(
                "apps/v1", "Deployment",
                defaultMetadata(),
                Map.of("replicas", 1),
                Map.of("availableReplicas", 1),
                Map.of()
        );
    }

    public static K8sResource deployment() {
        return new K8sResource(
                "apps/v1", "Deployment",
                new K8sMetadata("my-deployment", "default", "uid-deploy-1", "100",
                        Instant.now().minusSeconds(3600),
                        Map.of("app", "my-app"), Map.of()),
                Map.of("replicas", 3, "selector", Map.of("matchLabels", Map.of("app", "my-app"))),
                Map.of("availableReplicas", 3, "readyReplicas", 3),
                Map.of()
        );
    }

    public static K8sResource pod() {
        return new K8sResource(
                "v1", "Pod",
                new K8sMetadata("my-pod", "default", "uid-pod-1", "200",
                        Instant.now().minusSeconds(1800),
                        Map.of("app", "my-app"), Map.of()),
                Map.of("containers", java.util.List.of(Map.of("name", "app", "image", "nginx:latest"))),
                Map.of("phase", "Running"),
                Map.of()
        );
    }

    public static K8sResource service() {
        return new K8sResource(
                "v1", "Service",
                new K8sMetadata("my-service", "default", "uid-svc-1", "300",
                        Instant.now().minusSeconds(3600),
                        Map.of("app", "my-app"), Map.of()),
                Map.of("selector", Map.of("app", "my-app"), "ports", java.util.List.of(Map.of("port", 80))),
                Map.of("loadBalancer", Map.of()),
                Map.of()
        );
    }

    public static AccessReviewResult accessReviewAllowed() {
        return new AccessReviewResult(true, null);
    }

    public static AccessReviewResult accessReviewDenied() {
        return new AccessReviewResult(false, "User does not have permission");
    }

    public static WatchEvent watchEvent() {
        return new WatchEvent(WatchEventType.ADDED, defaultK8sResource(), "12345");
    }
}

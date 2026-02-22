package com.kubemanager.edge.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EdgeNodeTest {

    @Test
    void shouldCreateEdgeNodeWithOnlineStatus() {
        var status = new EdgeNodeStatus.Online(Instant.now());
        var spec = new EdgeNodeSpec("amd64", "linux", "us-west-1", "zone-a");
        var node = new EdgeNode("node-01", "uid-01", status, "1.15.0", "1.28.0",
                spec, null, null, Instant.now(), Map.of(), null);

        assertThat(node.name()).isEqualTo("node-01");
        assertThat(node.status()).isInstanceOf(EdgeNodeStatus.Online.class);
    }

    @Test
    void shouldCreateEdgeNodeWithOfflineStatus() {
        var status = new EdgeNodeStatus.Offline(Instant.now(), "heartbeat timeout");

        assertThat(status).isInstanceOf(EdgeNodeStatus.Offline.class);
        assertThat(status.reason()).isEqualTo("heartbeat timeout");
    }

    @Test
    void shouldCreateEdgeNodeWithUnknownStatus() {
        var status = new EdgeNodeStatus.Unknown();

        assertThat(status).isInstanceOf(EdgeNodeStatus.Unknown.class);
    }

    @Test
    void sealedInterface_shouldSupportPatternMatching() {
        EdgeNodeStatus status = new EdgeNodeStatus.Online(Instant.now());

        String result = switch (status) {
            case EdgeNodeStatus.Online online -> "ONLINE since " + online.since();
            case EdgeNodeStatus.Offline offline -> "OFFLINE: " + offline.reason();
            case EdgeNodeStatus.Unknown unknown -> "UNKNOWN";
        };

        assertThat(result).startsWith("ONLINE since ");
    }

    @Test
    void nodeResources_shouldHoldValues() {
        var resources = new NodeResources("4", "8Gi", "110");

        assertThat(resources.cpu()).isEqualTo("4");
        assertThat(resources.memory()).isEqualTo("8Gi");
        assertThat(resources.pods()).isEqualTo("110");
    }

    @Test
    void edgeNodeSpec_shouldHoldValues() {
        var spec = new EdgeNodeSpec("arm64", "linux", "ap-east-1", "zone-b");

        assertThat(spec.architecture()).isEqualTo("arm64");
        assertThat(spec.os()).isEqualTo("linux");
        assertThat(spec.region()).isEqualTo("ap-east-1");
    }
}

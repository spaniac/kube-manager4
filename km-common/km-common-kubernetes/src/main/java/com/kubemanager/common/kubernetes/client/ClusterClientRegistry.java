package com.kubemanager.common.kubernetes.client;

import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.kubernetes.exception.KubernetesErrorCode;
import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterClientRegistry {

    private final ConcurrentHashMap<String, ManagedCluster> registry = new ConcurrentHashMap<>();
    private final ClusterClientFactory factory;

    public record ManagedCluster(
            String clusterId,
            KubernetesClient client,
            Instant registeredAt,
            AtomicReference<String> healthStatus
    ) implements AutoCloseable {
        @Override
        public void close() {
            client.close();
        }
    }

    /**
     * 클러스터를 레지스트리에 등록하고 KubernetesClient를 생성합니다.
     */
    public ManagedCluster register(String clusterId, String kubeConfig) {
        var client = factory.create(kubeConfig);
        var managed = new ManagedCluster(
                clusterId,
                client,
                Instant.now(),
                new AtomicReference<>("UNKNOWN")
        );
        registry.put(clusterId, managed);
        log.info("Cluster registered: {}", clusterId);
        return managed;
    }

    /**
     * 클러스터를 레지스트리에서 제거하고 Client를 정리합니다.
     */
    public void deregister(String clusterId) {
        var managed = registry.remove(clusterId);
        if (managed != null) {
            managed.close();
            log.info("Cluster deregistered: {}", clusterId);
        }
    }

    /**
     * 특정 클러스터의 KubernetesClient를 반환합니다.
     */
    public KubernetesClient getClient(String clusterId) {
        var managed = registry.get(clusterId);
        if (managed == null) {
            throw new KmException(KubernetesErrorCode.K8S_RESOURCE_NOT_FOUND);
        }
        return managed.client();
    }

    /**
     * 모든 등록된 클러스터 ID를 반환합니다.
     */
    public Set<String> getRegisteredClusterIds() {
        return Set.copyOf(registry.keySet());
    }
}

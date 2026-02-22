package com.kubemanager.resource.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import com.kubemanager.common.kubernetes.impersonation.ImpersonationHelper;
import com.kubemanager.common.web.context.UserContext;
import com.kubemanager.resource.application.port.out.ClusterClientPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterClientAdapter implements ClusterClientPort {

    private final ClusterClientRegistry clusterClientRegistry;
    private final ImpersonationHelper impersonationHelper;

    @Override
    public KubernetesClient getImpersonatedClient(String clusterId) {
        KubernetesClient baseClient = clusterClientRegistry.getClient(clusterId);
        UserContext userContext = UserContext.current();

        // PLATFORM_ADMIN uses the base client directly (service account credentials)
        if (userContext == null || userContext.isPlatformAdmin()) {
            log.debug("Using base client for cluster {} (platformAdmin={})",
                    clusterId, userContext != null);
            return baseClient;
        }

        return impersonationHelper.configureImpersonation(
                baseClient,
                userContext.username(),
                userContext.roles() != null ? userContext.roles() : List.of()
        );
    }
}

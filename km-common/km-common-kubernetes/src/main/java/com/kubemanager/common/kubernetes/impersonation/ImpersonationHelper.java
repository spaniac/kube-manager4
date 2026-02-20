package com.kubemanager.common.kubernetes.impersonation;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.RequestConfig;
import io.fabric8.kubernetes.client.RequestConfigBuilder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ImpersonationHelper {

    /**
     * 주어진 KubernetesClient에 사용자 Impersonation 설정을 적용한 새 클라이언트를 반환합니다.
     */
    public KubernetesClient configureImpersonation(KubernetesClient client,
                                                    String username,
                                                    List<String> groups) {
        RequestConfig requestConfig = new RequestConfigBuilder()
                .withImpersonateUsername(username)
                .withImpersonateGroups(groups.toArray(new String[0]))
                .build();

        return (KubernetesClient) client.newClient(requestConfig);
    }
}

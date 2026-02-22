package com.kubemanager.common.kubernetes.client;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ClusterClientFactory 단위 테스트")
class ClusterClientFactoryTest {

    private ClusterClientFactory factory;

    private static final String SAMPLE_KUBECONFIG = """
            apiVersion: v1
            clusters:
            - cluster:
                server: https://kubernetes.example.com:6443
                insecure-skip-tls-verify: true
              name: test-cluster
            contexts:
            - context:
                cluster: test-cluster
                user: test-user
              name: test-context
            current-context: test-context
            kind: Config
            preferences: {}
            users:
            - name: test-user
              user:
                token: test-token-abc123
            """;

    @BeforeEach
    void setUp() {
        factory = new ClusterClientFactory();
    }

    @Test
    @DisplayName("kubeconfig 문자열로 KubernetesClient를 생성할 수 있다")
    void should_create_client_when_valid_kubeconfig() {
        KubernetesClient client = factory.create(SAMPLE_KUBECONFIG);

        assertThat(client).isNotNull();
        client.close();
    }

    @Test
    @DisplayName("생성된 클라이언트는 서버 URL 정보를 포함한다")
    void should_contain_server_url_when_created() {
        KubernetesClient client = factory.create(SAMPLE_KUBECONFIG);

        assertThat(client.getConfiguration().getMasterUrl())
                .contains("kubernetes.example.com");
        client.close();
    }
}

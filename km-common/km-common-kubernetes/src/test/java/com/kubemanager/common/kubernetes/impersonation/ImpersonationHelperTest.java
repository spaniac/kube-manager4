package com.kubemanager.common.kubernetes.impersonation;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.RequestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImpersonationHelper 단위 테스트")
class ImpersonationHelperTest {

    private ImpersonationHelper helper;

    @Mock
    private KubernetesClient client;

    @Mock
    private KubernetesClient impersonatedClient;

    @BeforeEach
    void setUp() {
        helper = new ImpersonationHelper();
    }

    @Test
    @DisplayName("사용자 이름과 그룹으로 impersonation 설정을 적용한 새 클라이언트를 반환한다")
    void should_return_new_client_when_impersonation_applied() {
        given(client.newClient(any(RequestConfig.class))).willReturn(impersonatedClient);

        KubernetesClient result = helper.configureImpersonation(client, "alice", List.of("dev-group"));

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(impersonatedClient);
    }

    @Test
    @DisplayName("impersonation 적용 시 newClient()에 RequestConfig가 전달된다")
    void should_pass_request_config_when_impersonation_applied() {
        given(client.newClient(any(RequestConfig.class))).willReturn(impersonatedClient);
        ArgumentCaptor<RequestConfig> configCaptor = ArgumentCaptor.forClass(RequestConfig.class);

        helper.configureImpersonation(client, "bob", List.of("team-a", "team-b"));

        verify(client).newClient(configCaptor.capture());
        RequestConfig captured = configCaptor.getValue();
        assertThat(captured.getImpersonateUsername()).isEqualTo("bob");
        assertThat(captured.getImpersonateGroups()).contains("team-a", "team-b");
    }

    @Test
    @DisplayName("빈 그룹 목록으로 impersonation을 설정할 수 있다")
    void should_configure_impersonation_when_empty_groups() {
        given(client.newClient(any(RequestConfig.class))).willReturn(impersonatedClient);

        KubernetesClient result = helper.configureImpersonation(client, "charlie", List.of());

        assertThat(result).isNotNull();
    }
}

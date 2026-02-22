package com.kubemanager.resource.application.service;

import com.kubemanager.resource.application.port.in.CheckAccessUseCase;
import com.kubemanager.resource.application.port.out.ClusterClientPort;
import com.kubemanager.resource.application.port.out.KubernetesAuthzPort;
import com.kubemanager.resource.support.TestFixtures;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccessReviewService 단위 테스트")
class AccessReviewServiceTest {

    @Mock private ClusterClientPort clusterClientPort;
    @Mock private KubernetesAuthzPort kubernetesAuthzPort;
    @Mock private KubernetesClient mockClient;

    @InjectMocks
    private AccessReviewService accessReviewService;

    @Test
    @DisplayName("checkAccess 허용 시 allowed=true 반환")
    void should_return_allowed_when_access_permitted() {
        var command = new CheckAccessUseCase.AccessReviewCommand(
                "cluster-1", "default", "pods", "get", "");
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesAuthzPort.checkAccess(mockClient, "default", "pods", "get", ""))
                .willReturn(TestFixtures.accessReviewAllowed());

        var result = accessReviewService.checkAccess(command);

        assertThat(result.allowed()).isTrue();
        assertThat(result.reason()).isNull();
    }

    @Test
    @DisplayName("checkAccess 거부 시 allowed=false 및 reason 반환")
    void should_return_denied_with_reason_when_access_denied() {
        var command = new CheckAccessUseCase.AccessReviewCommand(
                "cluster-1", "production", "secrets", "list", "");
        given(clusterClientPort.getImpersonatedClient("cluster-1")).willReturn(mockClient);
        given(kubernetesAuthzPort.checkAccess(mockClient, "production", "secrets", "list", ""))
                .willReturn(TestFixtures.accessReviewDenied());

        var result = accessReviewService.checkAccess(command);

        assertThat(result.allowed()).isFalse();
        assertThat(result.reason()).isNotBlank();
    }
}

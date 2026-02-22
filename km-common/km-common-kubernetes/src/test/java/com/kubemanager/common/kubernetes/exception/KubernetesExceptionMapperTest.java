package com.kubemanager.common.kubernetes.exception;

import com.kubemanager.common.core.exception.KmException;
import io.fabric8.kubernetes.api.model.Status;
import io.fabric8.kubernetes.client.KubernetesClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("KubernetesExceptionMapper 단위 테스트")
class KubernetesExceptionMapperTest {

    private KubernetesExceptionMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new KubernetesExceptionMapper();
    }

    private KubernetesClientException exceptionWithStatus(int code) {
        Status status = new Status();
        status.setCode(code);
        return new KubernetesClientException("error", code, status);
    }

    @Test
    @DisplayName("401 응답을 K8S_AUTH_FAILED KmException으로 변환한다")
    void should_map_to_auth_failed_when_401() {
        KubernetesClientException ex = exceptionWithStatus(401);

        KmException result = mapper.map(ex);

        assertThat(result.getCode()).isEqualTo(KubernetesErrorCode.K8S_AUTH_FAILED.getCode());
        assertThat(result.getHttpStatus()).isEqualTo(KubernetesErrorCode.K8S_AUTH_FAILED.getHttpStatus());
    }

    @Test
    @DisplayName("403 응답을 K8S_RBAC_DENIED KmException으로 변환한다")
    void should_map_to_rbac_denied_when_403() {
        KubernetesClientException ex = exceptionWithStatus(403);

        KmException result = mapper.map(ex);

        assertThat(result.getCode()).isEqualTo(KubernetesErrorCode.K8S_RBAC_DENIED.getCode());
    }

    @Test
    @DisplayName("404 응답을 K8S_RESOURCE_NOT_FOUND KmException으로 변환한다")
    void should_map_to_not_found_when_404() {
        KubernetesClientException ex = exceptionWithStatus(404);

        KmException result = mapper.map(ex);

        assertThat(result.getCode()).isEqualTo(KubernetesErrorCode.K8S_RESOURCE_NOT_FOUND.getCode());
    }

    @Test
    @DisplayName("409 응답을 K8S_RESOURCE_CONFLICT KmException으로 변환한다")
    void should_map_to_conflict_when_409() {
        KubernetesClientException ex = exceptionWithStatus(409);

        KmException result = mapper.map(ex);

        assertThat(result.getCode()).isEqualTo(KubernetesErrorCode.K8S_RESOURCE_CONFLICT.getCode());
    }

    @Test
    @DisplayName("422 응답을 K8S_VALIDATION_FAILED KmException으로 변환한다")
    void should_map_to_validation_failed_when_422() {
        KubernetesClientException ex = exceptionWithStatus(422);

        KmException result = mapper.map(ex);

        assertThat(result.getCode()).isEqualTo(KubernetesErrorCode.K8S_VALIDATION_FAILED.getCode());
    }

    @Test
    @DisplayName("그 외 상태 코드는 K8S_API_ERROR KmException으로 변환한다")
    void should_map_to_api_error_when_other_status_code() {
        KubernetesClientException ex = exceptionWithStatus(500);

        KmException result = mapper.map(ex);

        assertThat(result.getCode()).isEqualTo(KubernetesErrorCode.K8S_API_ERROR.getCode());
    }

    @Test
    @DisplayName("status가 null이면 K8S_CONNECTION_FAILED KmException으로 변환한다")
    void should_map_to_connection_failed_when_null_status() {
        KubernetesClientException ex = new KubernetesClientException("connection refused");

        KmException result = mapper.map(ex);

        assertThat(result.getCode()).isEqualTo(KubernetesErrorCode.K8S_CONNECTION_FAILED.getCode());
    }
}

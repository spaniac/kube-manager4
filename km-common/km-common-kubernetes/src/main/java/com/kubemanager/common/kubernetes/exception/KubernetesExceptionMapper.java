package com.kubemanager.common.kubernetes.exception;

import com.kubemanager.common.core.exception.KmException;
import io.fabric8.kubernetes.client.KubernetesClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KubernetesExceptionMapper {

    /**
     * Fabric8 KubernetesClientException → KmException 변환.
     */
    public KmException map(KubernetesClientException ex) {
        if (ex.getStatus() == null) {
            log.warn("K8s API error (no status): {}", ex.getMessage());
            return new KmException(KubernetesErrorCode.K8S_CONNECTION_FAILED, ex);
        }

        log.warn("K8s API error: code={}, reason={}, message={}",
                ex.getStatus().getCode(), ex.getStatus().getReason(), ex.getStatus().getMessage());

        return switch (ex.getStatus().getCode()) {
            case 401 -> new KmException(KubernetesErrorCode.K8S_AUTH_FAILED, ex);
            case 403 -> new KmException(KubernetesErrorCode.K8S_RBAC_DENIED, ex);
            case 404 -> new KmException(KubernetesErrorCode.K8S_RESOURCE_NOT_FOUND, ex);
            case 409 -> new KmException(KubernetesErrorCode.K8S_RESOURCE_CONFLICT, ex);
            case 422 -> new KmException(KubernetesErrorCode.K8S_VALIDATION_FAILED, ex);
            default  -> new KmException(KubernetesErrorCode.K8S_API_ERROR, ex);
        };
    }
}

package com.kubemanager.resource.application.port.out;

import com.kubemanager.resource.domain.model.AccessReviewResult;
import io.fabric8.kubernetes.client.KubernetesClient;

public interface KubernetesAuthzPort {

    AccessReviewResult checkAccess(KubernetesClient client, String namespace,
                                    String resource, String verb, String group);
}

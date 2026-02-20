package com.kubemanager.resource.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.exception.KubernetesExceptionMapper;
import com.kubemanager.resource.application.port.out.KubernetesAuthzPort;
import com.kubemanager.resource.domain.model.AccessReviewResult;

import io.fabric8.kubernetes.api.model.authorization.v1.SelfSubjectAccessReview;
import io.fabric8.kubernetes.api.model.authorization.v1.SelfSubjectAccessReviewBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesAuthzAdapter implements KubernetesAuthzPort {

    private final KubernetesExceptionMapper exceptionMapper;

    @Override
    public AccessReviewResult checkAccess(KubernetesClient client, String namespace,
                                           String resource, String verb, String group) {
        try {
            var reviewBuilder = new SelfSubjectAccessReviewBuilder()
                    .withNewSpec()
                    .withNewResourceAttributes()
                    .withNamespace(namespace)
                    .withResource(resource)
                    .withVerb(verb);

            if (group != null && !group.isBlank()) {
                reviewBuilder = reviewBuilder.withGroup(group);
            }

            SelfSubjectAccessReview review = reviewBuilder
                    .endResourceAttributes()
                    .endSpec()
                    .build();

            SelfSubjectAccessReview result = client.authorization().v1()
                    .selfSubjectAccessReview()
                    .create(review);

            boolean allowed = result.getStatus() != null && Boolean.TRUE.equals(result.getStatus().getAllowed());
            String reason = result.getStatus() != null ? result.getStatus().getReason() : null;

            return new AccessReviewResult(allowed, reason);
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }
}

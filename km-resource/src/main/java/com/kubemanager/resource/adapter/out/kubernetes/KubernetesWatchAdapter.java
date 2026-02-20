package com.kubemanager.resource.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.exception.KubernetesExceptionMapper;
import com.kubemanager.resource.application.port.out.KubernetesWatchPort;
import com.kubemanager.resource.domain.model.ResourceType;

import io.fabric8.kubernetes.api.model.GenericKubernetesResource;
import io.fabric8.kubernetes.api.model.GenericKubernetesResourceList;
import io.fabric8.kubernetes.api.model.ListOptionsBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import io.fabric8.kubernetes.client.Watch;
import io.fabric8.kubernetes.client.Watcher;
import io.fabric8.kubernetes.client.WatcherException;
import io.fabric8.kubernetes.client.dsl.Watchable;
import io.fabric8.kubernetes.client.dsl.base.ResourceDefinitionContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesWatchAdapter implements KubernetesWatchPort {

    private final KubernetesExceptionMapper exceptionMapper;

    @Override
    public void watchResources(KubernetesClient client, String resourceType,
                                String namespace, String labelSelector,
                                String resourceVersion, SseEmitter emitter) {
        try {
            ResourceType type = ResourceType.fromPathName(resourceType);
            ResourceDefinitionContext context = new ResourceDefinitionContext.Builder()
                    .withGroup(type.getGroup())
                    .withVersion(type.getVersion())
                    .withPlural(type.getPlural())
                    .withKind(type.getKind())
                    .withNamespaced(type.isNamespaceScoped())
                    .build();

            var operation = client.genericKubernetesResources(context);
            Watchable<GenericKubernetesResource> watchable = (namespace != null && !namespace.isBlank())
                    ? operation.inNamespace(namespace) : operation.inAnyNamespace();

            if (labelSelector != null && !labelSelector.isBlank()) {
                watchable = operation.inAnyNamespace().withLabelSelector(labelSelector);
                if (namespace != null && !namespace.isBlank()) {
                    watchable = operation.inNamespace(namespace).withLabelSelector(labelSelector);
                }
            }

            // Build ListOptions for resourceVersion
            var listOptionsBuilder = new ListOptionsBuilder();
            if (resourceVersion != null && !resourceVersion.isBlank()) {
                listOptionsBuilder.withResourceVersion(resourceVersion);
            }

            Watch watch = watchable.watch(listOptionsBuilder.build(), new Watcher<>() {
                @Override
                public void eventReceived(Action action, GenericKubernetesResource resource) {
                    try {
                        Map<String, Object> eventData = Map.of(
                                "type", action.name(),
                                "object", Map.of(
                                        "apiVersion", resource.getApiVersion(),
                                        "kind", resource.getKind(),
                                        "metadata", Map.of(
                                                "name", resource.getMetadata().getName(),
                                                "namespace", resource.getMetadata().getNamespace() != null
                                                        ? resource.getMetadata().getNamespace() : "",
                                                "resourceVersion", resource.getMetadata().getResourceVersion(),
                                                "uid", resource.getMetadata().getUid()
                                        )
                                )
                        );
                        emitter.send(SseEmitter.event()
                                .id(resource.getMetadata().getResourceVersion())
                                .name("resource-event")
                                .data(eventData));
                    } catch (IOException e) {
                        log.debug("SSE emitter closed for watch: {}", e.getMessage());
                        emitter.completeWithError(e);
                    }
                }

                @Override
                public void onClose(WatcherException cause) {
                    if (cause != null) {
                        log.warn("Watch closed with error: {}", cause.getMessage());
                        emitter.completeWithError(cause);
                    } else {
                        emitter.complete();
                    }
                }
            });

            emitter.onCompletion(watch::close);
            emitter.onTimeout(watch::close);
            emitter.onError(e -> watch.close());
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }
}

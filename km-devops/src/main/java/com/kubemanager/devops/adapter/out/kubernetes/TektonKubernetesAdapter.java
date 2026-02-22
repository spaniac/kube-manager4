package com.kubemanager.devops.adapter.out.kubernetes;

import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import com.kubemanager.devops.application.port.out.KubernetesTektonPort;
import com.kubemanager.devops.domain.exception.DevopsErrorCode;
import com.kubemanager.devops.domain.model.StepStatus;
import com.kubemanager.devops.domain.model.TaskRunStatus;

import io.fabric8.kubernetes.api.model.GenericKubernetesResource;
import io.fabric8.kubernetes.api.model.GenericKubernetesResourceList;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import io.fabric8.kubernetes.client.dsl.base.ResourceDefinitionContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class TektonKubernetesAdapter implements KubernetesTektonPort {

    private final ClusterClientRegistry clusterClientRegistry;

    private static final ResourceDefinitionContext PIPELINE_RUN_CONTEXT = new ResourceDefinitionContext.Builder()
            .withGroup("tekton.dev")
            .withVersion("v1")
            .withPlural("pipelineruns")
            .withKind("PipelineRun")
            .withNamespaced(true)
            .build();

    private static final ResourceDefinitionContext TASK_RUN_CONTEXT = new ResourceDefinitionContext.Builder()
            .withGroup("tekton.dev")
            .withVersion("v1")
            .withPlural("taskruns")
            .withKind("TaskRun")
            .withNamespaced(true)
            .build();

    @Override
    public String createPipelineRun(Long clusterId, String namespace, String pipelineName,
                                     Map<String, String> params) {
        try {
            KubernetesClient client = clusterClientRegistry.getClient(String.valueOf(clusterId));

            String runName = pipelineName + "-run-" + UUID.randomUUID().toString().substring(0, 8);

            GenericKubernetesResource pipelineRun = new GenericKubernetesResource();
            pipelineRun.setApiVersion("tekton.dev/v1");
            pipelineRun.setKind("PipelineRun");
            pipelineRun.getMetadata().setName(runName);
            pipelineRun.getMetadata().setNamespace(namespace);

            Map<String, Object> spec = new HashMap<>();
            spec.put("pipelineRef", Map.of("name", pipelineName));

            if (params != null && !params.isEmpty()) {
                var paramList = params.entrySet().stream()
                        .map(e -> Map.<String, Object>of("name", e.getKey(), "value", e.getValue()))
                        .toList();
                spec.put("params", paramList);
            }

            pipelineRun.setAdditionalProperty("spec", spec);

            client.genericKubernetesResources(PIPELINE_RUN_CONTEXT)
                    .inNamespace(namespace)
                    .resource(pipelineRun)
                    .create();

            log.info("Tekton PipelineRun created: name={}, namespace={}", runName, namespace);
            return runName;
        } catch (KubernetesClientException e) {
            log.error("Failed to create Tekton PipelineRun: {}", e.getMessage(), e);
            throw new KmException(DevopsErrorCode.TEKTON_OPERATION_FAILED, e);
        }
    }

    @Override
    public void cancelPipelineRun(Long clusterId, String namespace, String runName) {
        try {
            KubernetesClient client = clusterClientRegistry.getClient(String.valueOf(clusterId));

            GenericKubernetesResource existing = client.genericKubernetesResources(PIPELINE_RUN_CONTEXT)
                    .inNamespace(namespace)
                    .withName(runName)
                    .get();

            if (existing == null) {
                throw new KmException(DevopsErrorCode.PIPELINE_RUN_NOT_FOUND);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> spec = (Map<String, Object>) existing.getAdditionalProperties().get("spec");
            if (spec != null) {
                spec.put("status", "CancelledRunFinally");
            }

            client.genericKubernetesResources(PIPELINE_RUN_CONTEXT)
                    .inNamespace(namespace)
                    .resource(existing)
                    .update();

            log.info("Tekton PipelineRun cancelled: name={}, namespace={}", runName, namespace);
        } catch (KubernetesClientException e) {
            log.error("Failed to cancel Tekton PipelineRun: {}", e.getMessage(), e);
            throw new KmException(DevopsErrorCode.PIPELINE_CANCEL_FAILED, e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TaskRunStatus> getTaskRunStatuses(Long clusterId, String namespace, String runName) {
        try {
            KubernetesClient client = clusterClientRegistry.getClient(String.valueOf(clusterId));

            GenericKubernetesResourceList taskRuns = client.genericKubernetesResources(TASK_RUN_CONTEXT)
                    .inNamespace(namespace)
                    .withLabel("tekton.dev/pipelineRun", runName)
                    .list();

            return taskRuns.getItems().stream()
                    .map(tr -> {
                        String name = tr.getMetadata().getName();
                        Map<String, Object> trSpec = (Map<String, Object>) tr.getAdditionalProperties().get("spec");
                        String taskName = "";
                        if (trSpec != null && trSpec.get("taskRef") != null) {
                            Map<String, Object> taskRef = (Map<String, Object>) trSpec.get("taskRef");
                            taskName = (String) taskRef.getOrDefault("name", "");
                        }

                        Map<String, Object> statusMap = (Map<String, Object>) tr.getAdditionalProperties().get("status");
                        String status = "Unknown";
                        List<StepStatus> steps = Collections.emptyList();

                        if (statusMap != null) {
                            List<Map<String, Object>> conditions = (List<Map<String, Object>>) statusMap.get("conditions");
                            if (conditions != null && !conditions.isEmpty()) {
                                Map<String, Object> condition = conditions.get(0);
                                String conditionStatus = (String) condition.get("status");
                                String reason = (String) condition.getOrDefault("reason", "");
                                status = "True".equals(conditionStatus) ? "Succeeded" : reason;
                            }

                            List<Map<String, Object>> stepStatuses = (List<Map<String, Object>>) statusMap.get("steps");
                            if (stepStatuses != null) {
                                steps = stepStatuses.stream()
                                        .map(s -> {
                                            String stepName = (String) s.getOrDefault("name", "");
                                            String stepStatus = "Unknown";
                                            if (s.containsKey("terminated")) {
                                                Map<String, Object> terminated = (Map<String, Object>) s.get("terminated");
                                                stepStatus = (String) terminated.getOrDefault("reason", "Completed");
                                            } else if (s.containsKey("running")) {
                                                stepStatus = "Running";
                                            } else if (s.containsKey("waiting")) {
                                                stepStatus = "Waiting";
                                            }
                                            return new StepStatus(stepName, stepStatus, null, null);
                                        })
                                        .toList();
                            }
                        }

                        return new TaskRunStatus(name, taskName, status, steps);
                    })
                    .toList();
        } catch (KubernetesClientException e) {
            log.error("Failed to get TaskRun statuses: {}", e.getMessage(), e);
            throw new KmException(DevopsErrorCode.TEKTON_OPERATION_FAILED, e);
        }
    }
}

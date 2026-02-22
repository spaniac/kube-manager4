package com.kubemanager.devops.application.port.out;

import com.kubemanager.devops.domain.model.PipelineRun;
import com.kubemanager.devops.domain.model.TaskRunStatus;

import java.util.List;
import java.util.Map;

public interface KubernetesTektonPort {

    String createPipelineRun(Long clusterId, String namespace, String pipelineName,
                             Map<String, String> params);

    void cancelPipelineRun(Long clusterId, String namespace, String runName);

    List<TaskRunStatus> getTaskRunStatuses(Long clusterId, String namespace, String runName);
}

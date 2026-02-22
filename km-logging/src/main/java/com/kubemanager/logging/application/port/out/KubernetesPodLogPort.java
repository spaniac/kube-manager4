package com.kubemanager.logging.application.port.out;

public interface KubernetesPodLogPort {

    String getPodLogs(String kubeconfig, String namespace, String podName,
                      String container, Integer tailLines, Integer sinceSeconds);
}

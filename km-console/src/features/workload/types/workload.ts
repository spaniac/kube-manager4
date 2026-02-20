export type WorkloadResource = K8sDeployment | K8sStatefulSet | K8sDaemonSet | K8sJob | K8sCronJob;

export type PodLogResponse = {
  podName: string;
  containerName: string;
  logs: string;
};

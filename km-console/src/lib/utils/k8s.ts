export function getPodStatus(pod: K8sPod): string {
  if (pod.metadata.deletionTimestamp) return 'Terminating';

  const containerStatuses = pod.status?.containerStatuses ?? [];

  for (const cs of containerStatuses) {
    if (cs.state?.waiting?.reason) return cs.state.waiting.reason;
    if (cs.state?.terminated?.reason) return cs.state.terminated.reason;
  }

  return pod.status?.phase ?? 'Unknown';
}

export function getPodReadyCount(pod: K8sPod): string {
  const total = pod.spec.containers.length;
  const ready = (pod.status?.containerStatuses ?? []).filter((cs) => cs.ready).length;
  return `${ready}/${total}`;
}

export function getPodRestartCount(pod: K8sPod): number {
  return (pod.status?.containerStatuses ?? []).reduce(
    (sum, cs) => sum + cs.restartCount,
    0,
  );
}

export function getDeploymentReadyCount(deployment: K8sDeployment): string {
  const desired = deployment.spec.replicas ?? 0;
  const available = deployment.status?.availableReplicas ?? 0;
  return `${available}/${desired}`;
}

export function getStatefulSetReadyCount(sts: K8sStatefulSet): string {
  const desired = sts.spec.replicas ?? 0;
  const ready = sts.status?.readyReplicas ?? 0;
  return `${ready}/${desired}`;
}

export function getDaemonSetReadyCount(ds: K8sDaemonSet): string {
  const desired = ds.status?.desiredNumberScheduled ?? 0;
  const ready = ds.status?.numberReady ?? 0;
  return `${ready}/${desired}`;
}

export function getJobStatus(job: K8sJob): string {
  const conditions = job.status?.conditions ?? [];
  for (const c of conditions) {
    if (c.type === 'Complete' && c.status === 'True') return 'Completed';
    if (c.type === 'Failed' && c.status === 'True') return 'Failed';
  }
  if ((job.status?.active ?? 0) > 0) return 'Running';
  return 'Pending';
}

export function getNodeStatus(node: K8sNode): string {
  const conditions = node.status?.conditions ?? [];
  for (const c of conditions) {
    if (c.type === 'Ready') return c.status === 'True' ? 'Ready' : 'NotReady';
  }
  return 'Unknown';
}

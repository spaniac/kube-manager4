export type ClusterInfo = {
  id: number;
  name: string;
  displayName: string;
  type: 'K8S' | 'KUBEEDGE';
  connectionType: 'DIRECT' | 'TUNNEL';
  status: 'CONNECTED' | 'DISCONNECTED' | 'DEGRADED' | 'PENDING';
  version: string;
  nodeCount: number;
  apiServerUrl?: string;
  lastHeartbeatAt: string;
  labels?: Record<string, string>;
  description?: string;
  createdAt: string;
};

export type ClusterHealth = {
  clusterId: string;
  status: string;
  apiServerHealthy: boolean;
  etcdHealthy: boolean;
  schedulerHealthy: boolean;
  controllerManagerHealthy: boolean;
  checkedAt: string;
};

export type RegisterClusterRequest = {
  name: string;
  displayName?: string;
  description?: string;
  type: 'K8S' | 'KUBEEDGE';
  connectionType: 'DIRECT' | 'TUNNEL';
  kubeConfig: string;
  labels?: Record<string, string>;
};

export type UpdateClusterRequest = {
  displayName?: string;
  description?: string;
  labels?: Record<string, string>;
};

export type NodeInfo = {
  name: string;
  uid: string;
  status: string;
  roles: string[];
  kubeletVersion: string;
  osImage: string;
  containerRuntime: string;
  allocatable: Record<string, string>;
  capacity: Record<string, string>;
  createdAt: string;
};

export type ClusterSummary = {
  totalClusters: number;
  connectedClusters: number;
  totalNodes: number;
  totalPods: number;
  cpuUsagePercent: number;
  memoryUsagePercent: number;
};

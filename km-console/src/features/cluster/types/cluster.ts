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

export type ClusterHealth = ClusterInfo;

export type RegisterClusterRequest = {
  name: string;
  displayName?: string;
  description?: string;
  type: 'K8S' | 'KUBEEDGE';
  connectionType: 'DIRECT' | 'TUNNEL';
  kubeconfig: string;
  labels?: Record<string, string>;
};

export type UpdateClusterRequest = {
  displayName?: string;
  description?: string;
  labels?: Record<string, string>;
};

export type NodeResources = {
  cpu: string;
  memory: string;
  pods: string;
};

export type NodeInfo = {
  name: string;
  status: string;
  roles: string[];
  kubeletVersion: string;
  osImage: string;
  containerRuntime: string;
  allocatable: NodeResources;
  capacity: NodeResources;
  labels?: Record<string, string>;
};

export type ClusterSummary = {
  totalClusters: number;
  connectedClusters: number;
  totalNodes: number;
  totalPods: number;
  runningPods: number;
  cpuUsagePercent: number;
  memoryUsagePercent: number;
  countByStatus: Record<string, number>;
};

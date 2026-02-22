// K8s common resource types used across the application

type K8sObjectMeta = {
  name: string;
  namespace?: string;
  uid: string;
  resourceVersion: string;
  labels?: Record<string, string>;
  annotations?: Record<string, string>;
  creationTimestamp: string;
  deletionTimestamp?: string;
};

type K8sContainerState = {
  waiting?: { reason?: string; message?: string };
  running?: { startedAt?: string };
  terminated?: { reason?: string; exitCode?: number; startedAt?: string; finishedAt?: string };
};

type K8sContainerStatus = {
  name: string;
  ready: boolean;
  restartCount: number;
  state?: K8sContainerState;
  image: string;
  imageID: string;
};

type K8sContainer = {
  name: string;
  image: string;
  ports?: Array<{ containerPort: number; protocol?: string; name?: string }>;
  resources?: {
    requests?: Record<string, string>;
    limits?: Record<string, string>;
  };
  env?: Array<{ name: string; value?: string }>;
};

type K8sPodSpec = {
  containers: K8sContainer[];
  initContainers?: K8sContainer[];
  nodeName?: string;
  serviceAccountName?: string;
  restartPolicy?: string;
};

type K8sPodStatus = {
  phase?: string;
  conditions?: Array<{ type: string; status: string; lastTransitionTime?: string }>;
  containerStatuses?: K8sContainerStatus[];
  initContainerStatuses?: K8sContainerStatus[];
  hostIP?: string;
  podIP?: string;
  startTime?: string;
};

type K8sPod = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: K8sPodSpec;
  status?: K8sPodStatus;
};

type K8sDeploymentSpec = {
  replicas?: number;
  selector: { matchLabels: Record<string, string> };
  template: {
    metadata: { labels: Record<string, string> };
    spec: K8sPodSpec;
  };
  strategy?: { type: string };
};

type K8sDeploymentStatus = {
  replicas?: number;
  readyReplicas?: number;
  availableReplicas?: number;
  unavailableReplicas?: number;
  updatedReplicas?: number;
  conditions?: Array<{
    type: string;
    status: string;
    reason?: string;
    message?: string;
    lastTransitionTime?: string;
  }>;
};

type K8sDeployment = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: K8sDeploymentSpec;
  status?: K8sDeploymentStatus;
};

type K8sService = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    type: string;
    selector?: Record<string, string>;
    ports: Array<{
      port: number;
      targetPort: number | string;
      protocol?: string;
      name?: string;
      nodePort?: number;
    }>;
    clusterIP?: string;
    externalIPs?: string[];
    loadBalancerIP?: string;
  };
  status?: {
    loadBalancer?: { ingress?: Array<{ ip?: string; hostname?: string }> };
  };
};

type K8sIngress = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    ingressClassName?: string;
    rules?: Array<{
      host?: string;
      http?: {
        paths: Array<{
          path: string;
          pathType: string;
          backend: { service: { name: string; port: { number?: number; name?: string } } };
        }>;
      };
    }>;
    tls?: Array<{ hosts: string[]; secretName: string }>;
  };
  status?: {
    loadBalancer?: { ingress?: Array<{ ip?: string; hostname?: string }> };
  };
};

type K8sStatefulSet = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    replicas?: number;
    selector: { matchLabels: Record<string, string> };
    serviceName: string;
    template: { metadata: { labels: Record<string, string> }; spec: K8sPodSpec };
  };
  status?: {
    replicas?: number;
    readyReplicas?: number;
    currentReplicas?: number;
    updatedReplicas?: number;
  };
};

type K8sDaemonSet = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    selector: { matchLabels: Record<string, string> };
    template: { metadata: { labels: Record<string, string> }; spec: K8sPodSpec };
  };
  status?: {
    desiredNumberScheduled: number;
    currentNumberScheduled: number;
    numberReady: number;
    numberAvailable?: number;
    numberMisscheduled: number;
  };
};

type K8sJob = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    completions?: number;
    parallelism?: number;
    backoffLimit?: number;
    template: { spec: K8sPodSpec };
  };
  status?: {
    conditions?: Array<{ type: string; status: string; lastTransitionTime?: string }>;
    startTime?: string;
    completionTime?: string;
    succeeded?: number;
    failed?: number;
    active?: number;
  };
};

type K8sCronJob = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    schedule: string;
    suspend?: boolean;
    concurrencyPolicy?: string;
    jobTemplate: { spec: K8sJob['spec'] };
  };
  status?: {
    lastScheduleTime?: string;
    lastSuccessfulTime?: string;
    active?: Array<{ name: string; namespace: string }>;
  };
};

type K8sConfigMap = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  data?: Record<string, string>;
  binaryData?: Record<string, string>;
};

type K8sSecret = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  type: string;
  data?: Record<string, string>;
  stringData?: Record<string, string>;
};

type K8sNetworkPolicy = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    podSelector: { matchLabels?: Record<string, string> };
    policyTypes?: string[];
    ingress?: Array<Record<string, unknown>>;
    egress?: Array<Record<string, unknown>>;
  };
};

type K8sPersistentVolume = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    capacity: { storage: string };
    accessModes: string[];
    persistentVolumeReclaimPolicy?: string;
    storageClassName?: string;
  };
  status?: {
    phase: string;
  };
};

type K8sPersistentVolumeClaim = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    accessModes: string[];
    resources: { requests: { storage: string } };
    storageClassName?: string;
    volumeName?: string;
  };
  status?: {
    phase: string;
    capacity?: { storage: string };
  };
};

type K8sStorageClass = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  provisioner: string;
  reclaimPolicy?: string;
  volumeBindingMode?: string;
  allowVolumeExpansion?: boolean;
  parameters?: Record<string, string>;
};

type K8sNode = {
  apiVersion: string;
  kind: string;
  metadata: K8sObjectMeta;
  spec: {
    podCIDR?: string;
    taints?: Array<{ key: string; value?: string; effect: string }>;
  };
  status?: {
    conditions?: Array<{ type: string; status: string; reason?: string; message?: string }>;
    addresses?: Array<{ type: string; address: string }>;
    nodeInfo?: {
      kubeletVersion: string;
      osImage: string;
      containerRuntimeVersion: string;
      architecture: string;
    };
    allocatable?: Record<string, string>;
    capacity?: Record<string, string>;
  };
};

type K8sResource =
  | K8sPod
  | K8sDeployment
  | K8sService
  | K8sIngress
  | K8sStatefulSet
  | K8sDaemonSet
  | K8sJob
  | K8sCronJob
  | K8sConfigMap
  | K8sSecret
  | K8sNetworkPolicy
  | K8sPersistentVolume
  | K8sPersistentVolumeClaim
  | K8sStorageClass
  | K8sNode;

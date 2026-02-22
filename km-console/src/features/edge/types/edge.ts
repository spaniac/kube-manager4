export type EdgeNodeStatus = 'ONLINE' | 'OFFLINE' | 'UNKNOWN';

export type PropertyType = 'INT' | 'FLOAT' | 'STRING' | 'BOOLEAN';

export type AccessMode = 'READ_ONLY' | 'READ_WRITE';

export type EdgeNode = {
  name: string;
  uid: string;
  status: EdgeNodeStatus;
  edgeCoreVersion: string;
  kubeletVersion: string;
  architecture: string;
  os: string;
  region: string;
  location: string;
  lastHeartbeat?: string;
  labels: Record<string, string>;
};

export type ResourcesInfo = {
  cpu: string;
  memory: string;
  pods: string;
};

export type EdgeNodeDetail = {
  name: string;
  uid: string;
  status: EdgeNodeStatus;
  edgeCoreVersion: string;
  kubeletVersion: string;
  architecture: string;
  os: string;
  region: string;
  location: string;
  allocatable: ResourcesInfo;
  capacity: ResourcesInfo;
  lastHeartbeat?: string;
  labels: Record<string, string>;
};

export type EdgeDevice = {
  name: string;
  uid: string;
  namespace: string;
  deviceModelRef: string;
  edgeNodeName: string;
  status: 'ONLINE' | 'OFFLINE' | 'UNKNOWN';
  labels: Record<string, string>;
};

export type PropertyResponse = {
  name: string;
  desired: string;
  reported: string;
  reportedAt?: string;
};

export type EdgeDeviceDetail = {
  name: string;
  uid: string;
  namespace: string;
  deviceModelRef: string;
  edgeNodeName: string;
  status: 'ONLINE' | 'OFFLINE' | 'UNKNOWN';
  properties: PropertyResponse[];
  labels: Record<string, string>;
};

export type DeviceModelProperty = {
  name: string;
  description?: string;
  type: PropertyType;
  accessMode: AccessMode;
};

export type DeviceModel = {
  name: string;
  namespace: string;
  displayName?: string;
  description?: string;
  properties: DeviceModelProperty[];
  protocol: string;
};

export type CreateDeviceModelRequest = {
  clusterId: number;
  name: string;
  namespace: string;
  displayName?: string;
  protocol: string;
  description?: string;
  properties: DeviceModelProperty[];
};

export type OnboardingToken = {
  token: string;
  expiresAt: string;
  cloudCoreAddress: string;
  installCommand: string;
  nodeName: string;
};

export type CloudStreamStatus = {
  connected: boolean;
  cloudCoreAddress: string;
  connectedNodes: number;
  totalNodes: number;
};

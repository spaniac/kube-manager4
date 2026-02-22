export type MetricValue = [number, string];

export type MetricResult = {
  metric: Record<string, string>;
  values: MetricValue[];
};

export type MetricQueryResult = {
  resultType: 'matrix' | 'vector' | 'scalar';
  result: MetricResult[];
};

export type MetricQueryRequest = {
  clusterId: string;
  query: string;
  start: string;
  end: string;
  step: string;
};

export type PodStatusDistribution = Record<string, number>;

export type ClusterOverviewMetrics = {
  cpuUsagePercent: number;
  memoryUsagePercent: number;
  podCount: number;
  nodeCount: number;
  podStatusDistribution: PodStatusDistribution;
};

export type ClusterOverview = {
  clusterId: number;
  clusterName?: string;
  metrics: ClusterOverviewMetrics;
  timestamp: string;
};

export type DashboardPanel = {
  id: number;
  panelKey?: string;
  title: string;
  panelType: string;
  promqlQuery: string;
  positionX: number;
  positionY: number;
  width: number;
  height: number;
  options?: Record<string, unknown>;
  sortOrder: number;
};

export type Dashboard = {
  id: number;
  name: string;
  description?: string;
  clusterId: number;
  isDefault: boolean;
  panels: DashboardPanel[];
  createdBy: number;
  createdAt: string;
  updatedAt: string;
};

export type CreateDashboardPanelRequest = {
  panelKey?: string;
  title: string;
  panelType: string;
  promqlQuery: string;
  positionX: number;
  positionY: number;
  width: number;
  height: number;
  options?: Record<string, unknown>;
  sortOrder: number;
};

export type CreateDashboardRequest = {
  name: string;
  description?: string;
  clusterId: number;
  panels: CreateDashboardPanelRequest[];
};

export type UpdateDashboardRequest = {
  name?: string;
  description?: string;
  panels?: CreateDashboardPanelRequest[];
};

export type AlertSeverity = 'CRITICAL' | 'WARNING' | 'INFO';

export type AlertRule = {
  id: number;
  name: string;
  description?: string;
  clusterId: number;
  promqlExpr: string;
  severity: string;
  duration?: string;
  channelId?: number;
  labels?: Record<string, string>;
  annotations?: Record<string, string>;
  enabled: boolean;
  createdBy?: number;
  createdAt: string;
  updatedAt: string;
};

export type CreateAlertRuleRequest = {
  name: string;
  description?: string;
  clusterId: number;
  promqlExpr: string;
  severity: string;
  duration?: string;
  channelId?: number;
  labels?: Record<string, string>;
  annotations?: Record<string, string>;
  createdBy?: number;
};

export type UpdateAlertRuleRequest = {
  name?: string;
  description?: string;
  promqlExpr?: string;
  severity?: string;
  duration?: string;
  channelId?: number;
  labels?: Record<string, string>;
  annotations?: Record<string, string>;
  enabled?: boolean;
};

export type ActiveAlert = {
  name: string;
  state: string;
  severity: string;
  message: string;
  labels: Record<string, string>;
  activeAt: string;
};

export type MetricPreset = {
  id: number;
  name: string;
  category: string;
  displayName: string;
  promqlQuery: string;
  unit: string;
  description: string;
};

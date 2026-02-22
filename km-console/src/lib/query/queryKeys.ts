import type { PageParams } from '@/lib/api/types';
import type { AuditLogSearchParams } from '@/features/logging/types/logging';

export type ClusterFilters = PageParams & {
  status?: string;
  type?: string;
};

export type ResourceFilters = PageParams & {
  labelSelector?: string;
  fieldSelector?: string;
};

export const queryKeys = {
  clusters: {
    all: ['clusters'] as const,
    lists: () => [...queryKeys.clusters.all, 'list'] as const,
    list: (filters: ClusterFilters) => [...queryKeys.clusters.lists(), filters] as const,
    details: () => [...queryKeys.clusters.all, 'detail'] as const,
    detail: (clusterId: string) => [...queryKeys.clusters.details(), clusterId] as const,
    health: (clusterId: string) => [...queryKeys.clusters.detail(clusterId), 'health'] as const,
    nodes: (clusterId: string) => [...queryKeys.clusters.detail(clusterId), 'nodes'] as const,
    summary: () => [...queryKeys.clusters.all, 'summary'] as const,
  },

  resources: {
    all: (clusterId: string) => ['resources', clusterId] as const,
    byKind: (clusterId: string, kind: string) =>
      [...queryKeys.resources.all(clusterId), kind] as const,
    list: (clusterId: string, kind: string, namespace: string, filters?: ResourceFilters) =>
      [...queryKeys.resources.byKind(clusterId, kind), namespace, filters] as const,
    detail: (clusterId: string, kind: string, namespace: string, name: string) =>
      [...queryKeys.resources.byKind(clusterId, kind), namespace, name] as const,
  },

  user: {
    current: ['user', 'current'] as const,
    permissions: (scope: string) => ['user', 'permissions', scope] as const,
    list: (filters?: PageParams) => ['users', 'list', filters] as const,
  },

  roles: {
    all: ['roles'] as const,
    list: (filters?: PageParams) => [...queryKeys.roles.all, 'list', filters] as const,
  },

  dashboard: {
    summary: (clusterId?: string) => ['dashboard', 'summary', clusterId] as const,
  },

  workspaces: {
    all: ['workspaces'] as const,
    lists: () => [...queryKeys.workspaces.all, 'list'] as const,
    list: (filters?: PageParams) => [...queryKeys.workspaces.lists(), filters] as const,
    details: () => [...queryKeys.workspaces.all, 'detail'] as const,
    detail: (workspaceId: string) => [...queryKeys.workspaces.details(), workspaceId] as const,
    members: (workspaceId: string) =>
      [...queryKeys.workspaces.detail(workspaceId), 'members'] as const,
    namespaces: (workspaceId: string) =>
      [...queryKeys.workspaces.detail(workspaceId), 'namespaces'] as const,
    quota: (workspaceId: string) => [...queryKeys.workspaces.detail(workspaceId), 'quota'] as const,
  },

  monitoring: {
    all: ['monitoring'] as const,
    overview: (clusterId: string) => [...queryKeys.monitoring.all, 'overview', clusterId] as const,
    query: (clusterId: string, metric: string, start: string) =>
      [...queryKeys.monitoring.all, 'query', clusterId, metric, start] as const,
    dashboards: () => [...queryKeys.monitoring.all, 'dashboards'] as const,
    dashboard: (dashboardId: string) =>
      [...queryKeys.monitoring.dashboards(), dashboardId] as const,
    alertRules: () => [...queryKeys.monitoring.all, 'alert-rules'] as const,
    activeAlerts: () => [...queryKeys.monitoring.all, 'active-alerts'] as const,
    presets: () => [...queryKeys.monitoring.all, 'presets'] as const,
  },

  auditLog: {
    all: ['audit-logs'] as const,
    list: (filters?: AuditLogSearchParams) => [...queryKeys.auditLog.all, 'list', filters] as const,
    detail: (logId: string) => [...queryKeys.auditLog.all, 'detail', logId] as const,
    histogram: () => [...queryKeys.auditLog.all, 'histogram'] as const,
  },

  notification: {
    all: ['notifications'] as const,
    channels: () => [...queryKeys.notification.all, 'channels'] as const,
    subscriptions: () => [...queryKeys.notification.all, 'subscriptions'] as const,
    myNotifications: () => [...queryKeys.notification.all, 'me'] as const,
    unreadCount: () => [...queryKeys.notification.all, 'unread-count'] as const,
  },

  devops: {
    all: ['devops'] as const,
    pipelines: () => [...queryKeys.devops.all, 'pipelines'] as const,
    pipeline: (pipelineId: string) => [...queryKeys.devops.pipelines(), pipelineId] as const,
    pipelineRuns: (pipelineId: string) =>
      [...queryKeys.devops.pipeline(pipelineId), 'runs'] as const,
    gitRepositories: () => [...queryKeys.devops.all, 'git-repositories'] as const,
    argocd: () => [...queryKeys.devops.all, 'argocd'] as const,
  },

  appstore: {
    all: ['appstore'] as const,
    catalog: (search?: string, category?: string) =>
      [...queryKeys.appstore.all, 'catalog', search, category] as const,
    appDetail: (appId: string) => [...queryKeys.appstore.all, 'catalog', appId] as const,
    releases: () => [...queryKeys.appstore.all, 'releases'] as const,
    release: (releaseName: string) => [...queryKeys.appstore.releases(), releaseName] as const,
    repositories: () => [...queryKeys.appstore.all, 'repositories'] as const,
  },

  edge: {
    all: ['edge'] as const,
    nodes: () => [...queryKeys.edge.all, 'nodes'] as const,
    node: (nodeName: string) => [...queryKeys.edge.nodes(), nodeName] as const,
    devices: () => [...queryKeys.edge.all, 'devices'] as const,
    device: (deviceId: string) => [...queryKeys.edge.devices(), deviceId] as const,
    deviceModels: () => [...queryKeys.edge.all, 'device-models'] as const,
    cloudstream: () => [...queryKeys.edge.all, 'cloudstream'] as const,
  },
} as const;

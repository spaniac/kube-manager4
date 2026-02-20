import type { PageParams } from '@/lib/api/types';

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
    list: (filters: ClusterFilters) =>
      [...queryKeys.clusters.lists(), filters] as const,
    details: () => [...queryKeys.clusters.all, 'detail'] as const,
    detail: (clusterId: string) =>
      [...queryKeys.clusters.details(), clusterId] as const,
    health: (clusterId: string) =>
      [...queryKeys.clusters.detail(clusterId), 'health'] as const,
    nodes: (clusterId: string) =>
      [...queryKeys.clusters.detail(clusterId), 'nodes'] as const,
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
} as const;

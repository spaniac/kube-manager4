import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import { toPageResponse } from '@/lib/api/types';

export const workloadApi = {
  listDeployments: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sDeployment>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/deployments`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sDeployment[]>>();
    return toPageResponse(response.data);
  },

  getDeployment: async (
    clusterId: string,
    namespace: string,
    name: string,
  ): Promise<K8sDeployment> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/deployments/${name}`)
      .json<ApiResponse<K8sDeployment>>();
    return response.data;
  },

  listPods: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sPod>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/pods`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sPod[]>>();
    return toPageResponse(response.data);
  },

  getPod: async (clusterId: string, namespace: string, name: string): Promise<K8sPod> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/pods/${name}`)
      .json<ApiResponse<K8sPod>>();
    return response.data;
  },

  getPodLogs: async (
    clusterId: string,
    namespace: string,
    name: string,
    container?: string,
  ): Promise<string> => {
    const searchParams: Record<string, string> = {};
    if (container) searchParams['container'] = container;
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/pods/${name}/logs`, { searchParams })
      .json<ApiResponse<string>>();
    return response.data;
  },

  listStatefulSets: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sStatefulSet>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/statefulsets`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sStatefulSet[]>>();
    return toPageResponse(response.data);
  },

  listDaemonSets: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sDaemonSet>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/daemonsets`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sDaemonSet[]>>();
    return toPageResponse(response.data);
  },

  listJobs: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sJob>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/jobs`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sJob[]>>();
    return toPageResponse(response.data);
  },

  listCronJobs: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sCronJob>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/cronjobs`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sCronJob[]>>();
    return toPageResponse(response.data);
  },

  deleteResource: async (
    clusterId: string,
    namespace: string,
    resource: string,
    name: string,
  ): Promise<void> => {
    await apiClient.delete(`clusters/${clusterId}/k8s/namespaces/${namespace}/${resource}/${name}`);
  },
};

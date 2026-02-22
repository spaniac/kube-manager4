import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import { toPageResponse } from '@/lib/api/types';

export const networkApi = {
  listServices: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sService>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/services`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sService[]>>();
    return toPageResponse(response.data);
  },
  listIngresses: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sIngress>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/ingresses`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sIngress[]>>();
    return toPageResponse(response.data);
  },
  listNetworkPolicies: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sNetworkPolicy>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/network-policies`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sNetworkPolicy[]>>();
    return toPageResponse(response.data);
  },
};

import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';

export const networkApi = {
  listServices: async (clusterId: string, namespace: string, params?: PageParams): Promise<PageResponse<K8sService>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/services`, { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<K8sService>>>();
    return response.data;
  },
  listIngresses: async (clusterId: string, namespace: string, params?: PageParams): Promise<PageResponse<K8sIngress>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/ingresses`, { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<K8sIngress>>>();
    return response.data;
  },
  listNetworkPolicies: async (clusterId: string, namespace: string, params?: PageParams): Promise<PageResponse<K8sNetworkPolicy>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/network-policies`, { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<K8sNetworkPolicy>>>();
    return response.data;
  },
};

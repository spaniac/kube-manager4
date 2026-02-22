import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import { toPageResponse } from '@/lib/api/types';

export const configApi = {
  listConfigMaps: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sConfigMap>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/configmaps`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sConfigMap[]>>();
    return toPageResponse(response.data);
  },
  listSecrets: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sSecret>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/secrets`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sSecret[]>>();
    return toPageResponse(response.data);
  },
};

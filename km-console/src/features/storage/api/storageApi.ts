import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import { toPageResponse } from '@/lib/api/types';

export const storageApi = {
  listPVs: async (
    clusterId: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sPersistentVolume>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/persistent-volumes`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sPersistentVolume[]>>();
    return toPageResponse(response.data);
  },
  listPVCs: async (
    clusterId: string,
    namespace: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sPersistentVolumeClaim>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/persistent-volume-claims`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sPersistentVolumeClaim[]>>();
    return toPageResponse(response.data);
  },
  listStorageClasses: async (
    clusterId: string,
    params?: PageParams,
  ): Promise<PageResponse<K8sStorageClass>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/storage-classes`, {
        searchParams: params as Record<string, string>,
      })
      .json<ApiResponse<K8sStorageClass[]>>();
    return toPageResponse(response.data);
  },
};

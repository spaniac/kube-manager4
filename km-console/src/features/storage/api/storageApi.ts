import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';

export const storageApi = {
  listPVs: async (clusterId: string, params?: PageParams): Promise<PageResponse<K8sPersistentVolume>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/persistent-volumes`, { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<K8sPersistentVolume>>>();
    return response.data;
  },
  listPVCs: async (clusterId: string, namespace: string, params?: PageParams): Promise<PageResponse<K8sPersistentVolumeClaim>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/namespaces/${namespace}/persistent-volume-claims`, { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<K8sPersistentVolumeClaim>>>();
    return response.data;
  },
  listStorageClasses: async (clusterId: string, params?: PageParams): Promise<PageResponse<K8sStorageClass>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/k8s/storage-classes`, { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<K8sStorageClass>>>();
    return response.data;
  },
};

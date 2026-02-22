import { apiClient } from '@/lib/api/client';
import { toPageResponse } from '@/lib/api/types';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type {
  ClusterInfo,
  ClusterHealth,
  RegisterClusterRequest,
  UpdateClusterRequest,
  NodeInfo,
  ClusterSummary,
} from '../types/cluster';

export const clusterApi = {
  list: async (params?: PageParams): Promise<PageResponse<ClusterInfo>> => {
    const response = await apiClient
      .get('clusters', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<ClusterInfo>>>();
    return response.data;
  },

  getById: async (clusterId: string): Promise<ClusterInfo> => {
    const response = await apiClient.get(`clusters/${clusterId}`).json<ApiResponse<ClusterInfo>>();
    return response.data;
  },

  register: async (request: RegisterClusterRequest): Promise<ClusterInfo> => {
    const response = await apiClient
      .post('clusters', { json: request })
      .json<ApiResponse<ClusterInfo>>();
    return response.data;
  },

  update: async (clusterId: string, request: UpdateClusterRequest): Promise<ClusterInfo> => {
    const response = await apiClient
      .put(`clusters/${clusterId}`, { json: request })
      .json<ApiResponse<ClusterInfo>>();
    return response.data;
  },

  delete: async (clusterId: string): Promise<void> => {
    await apiClient.delete(`clusters/${clusterId}`);
  },

  healthCheck: async (clusterId: string): Promise<ClusterHealth> => {
    const response = await apiClient
      .post(`clusters/${clusterId}/health-check`)
      .json<ApiResponse<ClusterHealth>>();
    return response.data;
  },

  listNodes: async (clusterId: string, params?: PageParams): Promise<PageResponse<NodeInfo>> => {
    const response = await apiClient
      .get(`clusters/${clusterId}/nodes`, { searchParams: params as Record<string, string> })
      .json<ApiResponse<NodeInfo[]>>();
    return toPageResponse(response.data);
  },

  getSummary: async (): Promise<ClusterSummary> => {
    const response = await apiClient.get('clusters/summary').json<ApiResponse<ClusterSummary>>();
    return response.data;
  },
};

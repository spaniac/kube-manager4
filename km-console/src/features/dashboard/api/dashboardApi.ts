import { apiClient } from '@/lib/api/client';
import type { ApiResponse } from '@/lib/api/types';
import type { ClusterSummary } from '@/features/cluster/types/cluster';

export const dashboardApi = {
  getSummary: async (): Promise<ClusterSummary> => {
    const response = await apiClient
      .get('clusters/summary')
      .json<ApiResponse<ClusterSummary>>();
    return response.data;
  },
};

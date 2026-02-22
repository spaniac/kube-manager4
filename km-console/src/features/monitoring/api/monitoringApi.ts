import { apiClient } from '@/lib/api/client';
import { toPageResponse } from '@/lib/api/types';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type {
  MetricQueryResult,
  MetricQueryRequest,
  ClusterOverview,
  Dashboard,
  CreateDashboardRequest,
  UpdateDashboardRequest,
  AlertRule,
  CreateAlertRuleRequest,
  UpdateAlertRuleRequest,
  ActiveAlert,
  MetricPreset,
} from '../types/monitoring';

export const monitoringApi = {
  queryRange: async (request: MetricQueryRequest): Promise<MetricQueryResult> => {
    const response = await apiClient
      .post('monitoring/query-range', { json: request })
      .json<ApiResponse<MetricQueryResult>>();
    return response.data;
  },

  getClusterOverview: async (clusterId: string): Promise<ClusterOverview> => {
    const response = await apiClient
      .get(`monitoring/clusters/${clusterId}/overview`)
      .json<ApiResponse<ClusterOverview>>();
    return response.data;
  },

  getPresets: async (): Promise<MetricPreset[]> => {
    const response = await apiClient.get('monitoring/presets').json<ApiResponse<MetricPreset[]>>();
    return response.data;
  },

  listDashboards: async (params?: PageParams): Promise<PageResponse<Dashboard>> => {
    const response = await apiClient
      .get('monitoring/dashboards', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<Dashboard>>>();
    return response.data;
  },

  getDashboard: async (dashboardId: string): Promise<Dashboard> => {
    const response = await apiClient
      .get(`monitoring/dashboards/${dashboardId}`)
      .json<ApiResponse<Dashboard>>();
    return response.data;
  },

  createDashboard: async (request: CreateDashboardRequest): Promise<Dashboard> => {
    const response = await apiClient
      .post('monitoring/dashboards', { json: request })
      .json<ApiResponse<Dashboard>>();
    return response.data;
  },

  updateDashboard: async (
    dashboardId: string,
    request: UpdateDashboardRequest,
  ): Promise<Dashboard> => {
    const response = await apiClient
      .put(`monitoring/dashboards/${dashboardId}`, { json: request })
      .json<ApiResponse<Dashboard>>();
    return response.data;
  },

  deleteDashboard: async (dashboardId: string): Promise<void> => {
    await apiClient.delete(`monitoring/dashboards/${dashboardId}`);
  },

  listAlertRules: async (params?: PageParams): Promise<PageResponse<AlertRule>> => {
    const response = await apiClient
      .get('monitoring/alert-rules', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<AlertRule>>>();
    return response.data;
  },

  createAlertRule: async (request: CreateAlertRuleRequest): Promise<AlertRule> => {
    const response = await apiClient
      .post('monitoring/alert-rules', { json: request })
      .json<ApiResponse<AlertRule>>();
    return response.data;
  },

  updateAlertRule: async (
    ruleId: string,
    request: UpdateAlertRuleRequest,
  ): Promise<AlertRule> => {
    const response = await apiClient
      .put(`monitoring/alert-rules/${ruleId}`, { json: request })
      .json<ApiResponse<AlertRule>>();
    return response.data;
  },

  deleteAlertRule: async (ruleId: string): Promise<void> => {
    await apiClient.delete(`monitoring/alert-rules/${ruleId}`);
  },

  listActiveAlerts: async (params?: PageParams): Promise<PageResponse<ActiveAlert>> => {
    const response = await apiClient
      .get('monitoring/alerts', { searchParams: params as Record<string, string> })
      .json<ApiResponse<ActiveAlert[]>>();
    return toPageResponse(response.data);
  },
};

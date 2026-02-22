import { apiClient } from '@/lib/api/client';
import { toPageResponse } from '@/lib/api/types';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type {
  AppTemplate,
  AppDetail,
  AppRelease,
  CreateReleaseRequest,
  UpdateReleaseRequest,
  ChartRepository,
  CreateChartRepositoryRequest,
  CatalogSearchParams,
} from '../types/appstore';

export const appstoreApi = {
  listCatalog: async (params?: CatalogSearchParams): Promise<PageResponse<AppTemplate>> => {
    const response = await apiClient
      .get('appstore/catalog', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<AppTemplate>>>();
    return response.data;
  },

  getAppDetail: async (appId: string): Promise<AppDetail> => {
    const response = await apiClient
      .get(`appstore/catalog/${appId}`)
      .json<ApiResponse<AppDetail>>();
    return response.data;
  },

  listReleases: async (params?: PageParams): Promise<PageResponse<AppRelease>> => {
    const response = await apiClient
      .get('appstore/releases', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<AppRelease>>>();
    return response.data;
  },

  getRelease: async (releaseName: string): Promise<AppRelease> => {
    const response = await apiClient
      .get(`appstore/releases/${releaseName}`)
      .json<ApiResponse<AppRelease>>();
    return response.data;
  },

  installApp: async (request: CreateReleaseRequest): Promise<AppRelease> => {
    const response = await apiClient
      .post('appstore/releases', { json: request })
      .json<ApiResponse<AppRelease>>();
    return response.data;
  },

  upgradeRelease: async (
    releaseName: string,
    request: UpdateReleaseRequest,
  ): Promise<AppRelease> => {
    const response = await apiClient
      .put(`appstore/releases/${releaseName}`, { json: request })
      .json<ApiResponse<AppRelease>>();
    return response.data;
  },

  uninstallRelease: async (releaseName: string): Promise<void> => {
    await apiClient.delete(`appstore/releases/${releaseName}`);
  },

  listRepositories: async (params?: PageParams): Promise<PageResponse<ChartRepository>> => {
    const response = await apiClient
      .get('appstore/repositories', { searchParams: params as Record<string, string> })
      .json<ApiResponse<ChartRepository[]>>();
    return toPageResponse(response.data);
  },

  createRepository: async (request: CreateChartRepositoryRequest): Promise<ChartRepository> => {
    const response = await apiClient
      .post('appstore/repositories', { json: request })
      .json<ApiResponse<ChartRepository>>();
    return response.data;
  },

  deleteRepository: async (repoId: string): Promise<void> => {
    await apiClient.delete(`appstore/repositories/${repoId}`);
  },

  syncRepository: async (repoId: string): Promise<void> => {
    await apiClient.post(`appstore/repositories/${repoId}/sync`);
  },
};

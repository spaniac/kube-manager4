import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type {
  WorkspaceInfo,
  WorkspaceMember,
  NamespaceBinding,
  WorkspaceQuota,
  CreateWorkspaceRequest,
  UpdateWorkspaceRequest,
  AddMemberRequest,
  BindNamespaceRequest,
  SetQuotaRequest,
} from '../types/workspace';

export const workspaceApi = {
  list: async (params?: PageParams): Promise<PageResponse<WorkspaceInfo>> => {
    const response = await apiClient
      .get('workspaces', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<WorkspaceInfo>>>();
    return response.data;
  },

  getById: async (workspaceId: string): Promise<WorkspaceInfo> => {
    const response = await apiClient
      .get(`workspaces/${workspaceId}`)
      .json<ApiResponse<WorkspaceInfo>>();
    return response.data;
  },

  create: async (request: CreateWorkspaceRequest): Promise<WorkspaceInfo> => {
    const response = await apiClient
      .post('workspaces', { json: request })
      .json<ApiResponse<WorkspaceInfo>>();
    return response.data;
  },

  update: async (workspaceId: string, request: UpdateWorkspaceRequest): Promise<WorkspaceInfo> => {
    const response = await apiClient
      .put(`workspaces/${workspaceId}`, { json: request })
      .json<ApiResponse<WorkspaceInfo>>();
    return response.data;
  },

  delete: async (workspaceId: string): Promise<void> => {
    await apiClient.delete(`workspaces/${workspaceId}`);
  },

  listMembers: async (workspaceId: string): Promise<WorkspaceMember[]> => {
    const response = await apiClient
      .get(`workspaces/${workspaceId}/members`)
      .json<ApiResponse<WorkspaceMember[]>>();
    return response.data;
  },

  addMember: async (workspaceId: string, request: AddMemberRequest): Promise<WorkspaceMember> => {
    const response = await apiClient
      .post(`workspaces/${workspaceId}/members`, { json: request })
      .json<ApiResponse<WorkspaceMember>>();
    return response.data;
  },

  removeMember: async (workspaceId: string, userId: string): Promise<void> => {
    await apiClient.delete(`workspaces/${workspaceId}/members/${userId}`);
  },

  listNamespaces: async (workspaceId: string): Promise<NamespaceBinding[]> => {
    const response = await apiClient
      .get(`workspaces/${workspaceId}/namespaces`)
      .json<ApiResponse<NamespaceBinding[]>>();
    return response.data;
  },

  bindNamespace: async (
    workspaceId: string,
    request: BindNamespaceRequest,
  ): Promise<NamespaceBinding> => {
    const response = await apiClient
      .post(`workspaces/${workspaceId}/namespaces`, { json: request })
      .json<ApiResponse<NamespaceBinding>>();
    return response.data;
  },

  unbindNamespace: async (workspaceId: string, bindingId: string): Promise<void> => {
    await apiClient.delete(`workspaces/${workspaceId}/namespaces/${bindingId}`);
  },

  getQuota: async (workspaceId: string): Promise<WorkspaceQuota> => {
    const response = await apiClient
      .get(`workspaces/${workspaceId}/quota`)
      .json<ApiResponse<WorkspaceQuota>>();
    return response.data;
  },

  setQuota: async (workspaceId: string, request: SetQuotaRequest): Promise<WorkspaceQuota> => {
    const response = await apiClient
      .put(`workspaces/${workspaceId}/quota`, { json: request })
      .json<ApiResponse<WorkspaceQuota>>();
    return response.data;
  },
};

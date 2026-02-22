import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import { toPageResponse } from '@/lib/api/types';
import type { UserListItem, Role } from '../types/accessControl';

type BackendPermission = { resource: string; actions: string[] };
type BackendRole = {
  id: number;
  name: string;
  scope: string;
  displayName: string;
  description?: string;
  permissions: BackendPermission[];
  builtIn: boolean;
  createdAt: string;
  updatedAt?: string;
};

export const accessControlApi = {
  listUsers: async (params?: PageParams): Promise<PageResponse<UserListItem>> => {
    const response = await apiClient
      .get('users', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<UserListItem>>>();
    return response.data;
  },
  listRoles: async (): Promise<PageResponse<Role>> => {
    const response = await apiClient
      .get('roles')
      .json<ApiResponse<BackendRole[]>>();
    const roles: Role[] = response.data.map((r) => ({
      id: r.id,
      name: r.name,
      scope: r.scope,
      displayName: r.displayName,
      description: r.description,
      permissions: r.permissions.map((p) => `${p.resource}:${p.actions.join(',')}`),
      isSystem: r.builtIn,
      createdAt: r.createdAt,
      updatedAt: r.updatedAt,
    }));
    return toPageResponse(roles);
  },
};

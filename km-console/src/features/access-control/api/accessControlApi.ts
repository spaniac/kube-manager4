import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type { UserListItem, Role } from '../types/accessControl';

export const accessControlApi = {
  listUsers: async (params?: PageParams): Promise<PageResponse<UserListItem>> => {
    const response = await apiClient
      .get('users', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<UserListItem>>>();
    return response.data;
  },
  listRoles: async (params?: PageParams): Promise<PageResponse<Role>> => {
    const response = await apiClient
      .get('roles', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<Role>>>();
    return response.data;
  },
};

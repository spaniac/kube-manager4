import { apiClient } from '@/lib/api/client';
import type { ApiResponse } from '@/lib/api/types';
import type { LoginRequest, LoginResponse, TokenResponse, User } from '../types/auth';

export const authApi = {
  login: async (request: LoginRequest): Promise<LoginResponse> => {
    const response = await apiClient
      .post('auth/login', { json: request })
      .json<ApiResponse<LoginResponse>>();
    return response.data;
  },

  logout: async (): Promise<void> => {
    await apiClient.post('auth/logout');
  },

  refreshToken: async (refreshToken: string): Promise<TokenResponse> => {
    const response = await apiClient
      .post('auth/token/refresh', { json: { refreshToken } })
      .json<ApiResponse<TokenResponse>>();
    return response.data;
  },

  getCurrentUser: async (): Promise<User> => {
    const response = await apiClient
      .get('users/me')
      .json<ApiResponse<User>>();
    return response.data;
  },
};

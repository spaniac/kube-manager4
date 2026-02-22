import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse } from '@/lib/api/types';
import type { AuditLog, AuditLogSearchParams, AuditLogHistogram, AuditLogHistogramBucket } from '../types/logging';

export const loggingApi = {
  searchAuditLogs: async (params?: AuditLogSearchParams): Promise<PageResponse<AuditLog>> => {
    const response = await apiClient
      .get('audit-logs', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<AuditLog>>>();
    return response.data;
  },

  getAuditLog: async (logId: string): Promise<AuditLog> => {
    const response = await apiClient.get(`audit-logs/${logId}`).json<ApiResponse<AuditLog>>();
    return response.data;
  },

  getHistogram: async (params?: {
    startTime?: string;
    endTime?: string;
    interval?: string;
  }): Promise<AuditLogHistogram> => {
    const response = await apiClient
      .get('audit-logs/histogram', { searchParams: params as Record<string, string> })
      .json<ApiResponse<AuditLogHistogramBucket[]>>();
    return { buckets: response.data };
  },
};

import { apiClient } from '@/lib/api/client';
import type { ApiResponse, PageResponse, PageParams } from '@/lib/api/types';
import type {
  NotificationChannel,
  CreateChannelRequest,
  UpdateChannelRequest,
  Subscription,
  CreateSubscriptionRequest,
  UpdateSubscriptionRequest,
  InAppNotification,
  UnreadCount,
} from '../types/notification';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';

export const notificationApi = {
  // Channels
  listChannels: async (params?: PageParams): Promise<PageResponse<NotificationChannel>> => {
    const response = await apiClient
      .get('notifications/channels', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<NotificationChannel>>>();
    return response.data;
  },

  createChannel: async (request: CreateChannelRequest): Promise<NotificationChannel> => {
    const response = await apiClient
      .post('notifications/channels', { json: request })
      .json<ApiResponse<NotificationChannel>>();
    return response.data;
  },

  updateChannel: async (
    channelId: string,
    request: UpdateChannelRequest,
  ): Promise<NotificationChannel> => {
    const response = await apiClient
      .put(`notifications/channels/${channelId}`, { json: request })
      .json<ApiResponse<NotificationChannel>>();
    return response.data;
  },

  deleteChannel: async (channelId: string): Promise<void> => {
    await apiClient.delete(`notifications/channels/${channelId}`);
  },

  testChannel: async (channelId: string): Promise<void> => {
    await apiClient.post(`notifications/channels/${channelId}/test`);
  },

  // Subscriptions
  listSubscriptions: async (): Promise<Subscription[]> => {
    const response = await apiClient
      .get('notifications/subscriptions')
      .json<ApiResponse<Subscription[]>>();
    return response.data;
  },

  createSubscription: async (request: CreateSubscriptionRequest): Promise<Subscription> => {
    const response = await apiClient
      .post('notifications/subscriptions', { json: request })
      .json<ApiResponse<Subscription>>();
    return response.data;
  },

  updateSubscription: async (
    subscriptionId: string,
    request: UpdateSubscriptionRequest,
  ): Promise<Subscription> => {
    const response = await apiClient
      .put(`notifications/subscriptions/${subscriptionId}`, { json: request })
      .json<ApiResponse<Subscription>>();
    return response.data;
  },

  deleteSubscription: async (subscriptionId: string): Promise<void> => {
    await apiClient.delete(`notifications/subscriptions/${subscriptionId}`);
  },

  // In-App Notifications
  listMyNotifications: async (params?: PageParams): Promise<PageResponse<InAppNotification>> => {
    const response = await apiClient
      .get('notifications/me', { searchParams: params as Record<string, string> })
      .json<ApiResponse<PageResponse<InAppNotification>>>();
    return response.data;
  },

  markAsRead: async (notificationId: string): Promise<void> => {
    await apiClient.put(`notifications/me/${notificationId}/read`);
  },

  markAllAsRead: async (): Promise<void> => {
    await apiClient.put('notifications/me/read-all');
  },

  getUnreadCount: async (): Promise<UnreadCount> => {
    const response = await apiClient
      .get('notifications/me/unread-count')
      .json<ApiResponse<UnreadCount>>();
    return response.data;
  },

  // SSE Stream URL
  getStreamUrl: (): string => {
    const token = localStorage.getItem('km-access-token');
    const baseUrl = `${API_BASE_URL}/api/v1/notifications/me/stream`;
    return token ? `${baseUrl}?token=${encodeURIComponent(token)}` : baseUrl;
  },
};

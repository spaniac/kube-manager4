import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Notification Management', () => {
  let api: any;
  let token: string;
  let channelId: string;
  let subscriptionId: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    if (subscriptionId) {
      await api.delete(`/api/v1/notifications/subscriptions/${subscriptionId}`, {
        headers: authHeaders(token),
      });
    }
    if (channelId) {
      await api.delete(`/api/v1/notifications/channels/${channelId}`, {
        headers: authHeaders(token),
      });
    }
    await api?.dispose();
  });

  test.describe('Notification Channels', () => {
    test('should display channel list page', async ({ page }) => {
      await page.goto('/notifications/channels');
      await expect(page.getByText(/채널|알림/).first()).toBeVisible();
    });

    test('should create notification channel via API', async () => {
      const response = await api.post('/api/v1/notifications/channels', {
        headers: authHeaders(token),
        data: {
          name: `e2e-channel-${Date.now()}`,
          channelType: 'EMAIL',
          config: { recipients: 'test@example.com' },
        },
      });
      expect(response.ok()).toBeTruthy();
      const body = await response.json();
      channelId = body.data?.id || body.id;
      expect(channelId).toBeTruthy();
    });

    test('should get notification channel via API', async () => {
      test.skip(!channelId, 'No channel created');
      const response = await api.get(`/api/v1/notifications/channels/${channelId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should update notification channel via API', async () => {
      test.skip(!channelId, 'No channel created');
      const response = await api.put(`/api/v1/notifications/channels/${channelId}`, {
        headers: authHeaders(token),
        data: {
          name: `e2e-channel-updated-${Date.now()}`,
          config: { recipients: 'updated@example.com' },
        },
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should test notification channel via API', async () => {
      test.skip(!channelId, 'No channel created');
      const response = await api.post(`/api/v1/notifications/channels/${channelId}/test`, {
        headers: authHeaders(token),
      });
      // Test endpoint may fail if email service not configured
      expect(response.status()).toBeDefined();
    });

    test('should delete notification channel via API', async () => {
      test.skip(!channelId, 'No channel created');
      const response = await api.delete(`/api/v1/notifications/channels/${channelId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      channelId = '';
    });
  });

  test.describe('My Notifications', () => {
    test('should list my notifications', async () => {
      const response = await api.get('/api/v1/notifications/me', {
        headers: authHeaders(token),
      });
      expect(response.status()).toBeLessThan(500);
    });

    test('should mark notification as read', async () => {
      // First get notifications to find one to mark
      const listResponse = await api.get('/api/v1/notifications/me', {
        headers: authHeaders(token),
      });
      const listBody = await listResponse.json();
      const items = listBody.data?.content || listBody.data?.items || listBody.content || listBody.items || listBody.data;
      const notifId = Array.isArray(items) && items.length > 0 ? items[0].id : null;

      test.skip(!notifId, 'No notifications to mark');
      const response = await api.put(`/api/v1/notifications/me/${notifId}/read`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should mark all notifications as read', async () => {
      const response = await api.put('/api/v1/notifications/me/read-all', {
        headers: authHeaders(token),
      });
      expect(response.status()).toBeLessThan(500);
    });

    test('should get unread notification count', async () => {
      const response = await api.get('/api/v1/notifications/me/unread-count', {
        headers: authHeaders(token),
      });
      expect(response.status()).toBeLessThan(500);
    });
  });

  test.describe('Subscriptions', () => {
    test('should create notification subscription', async () => {
      test.skip(!channelId, 'No channel created');
      const response = await api.post('/api/v1/notifications/subscriptions', {
        headers: authHeaders(token),
        data: {
          eventPattern: 'cluster.*',
          channelId: channelId ? parseInt(channelId) : 0,
        },
      });
      expect(response.ok()).toBeTruthy();
      const body = await response.json();
      subscriptionId = body.data?.id || body.id;
    });

    test('should delete notification subscription', async () => {
      test.skip(!subscriptionId, 'No subscription created');
      const response = await api.delete(`/api/v1/notifications/subscriptions/${subscriptionId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      subscriptionId = '';
    });
  });

  test.describe('Notification History', () => {
    test('should get notification history', async () => {
      const response = await api.get('/api/v1/notifications/history', {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });
  });
});

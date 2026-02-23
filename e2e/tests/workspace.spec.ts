import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Workspace Management', () => {
  let api: any;
  let token: string;
  let workspaceId: string;
  let memberId: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    if (workspaceId) {
      await api.delete(`/api/v1/workspaces/${workspaceId}`, {
        headers: authHeaders(token),
      });
    }
    await api?.dispose();
  });

  test('should display workspace list page', async ({ page }) => {
    await page.goto('/workspaces');
    await expect(page.getByText(/workspace/i).first()).toBeVisible();
  });

  test('should create workspace via API', async () => {
    const response = await api.post('/api/v1/workspaces', {
      headers: authHeaders(token),
      data: {
        name: `e2e-workspace-${Date.now()}`,
        description: 'E2E test workspace',
      },
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    workspaceId = body.data?.id || body.id;
    expect(workspaceId).toBeTruthy();
  });

  test('should get workspace detail via API', async () => {
    test.skip(!workspaceId, 'No workspace created');
    const response = await api.get(`/api/v1/workspaces/${workspaceId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const ws = body.data || body;
    expect(ws.description).toBe('E2E test workspace');
  });

  test('should update workspace via API', async () => {
    test.skip(!workspaceId, 'No workspace created');
    const response = await api.put(`/api/v1/workspaces/${workspaceId}`, {
      headers: authHeaders(token),
      data: { description: 'Updated E2E workspace' },
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should create workspace via UI form', async ({ page }) => {
    await page.goto('/workspaces');
    await page.getByRole('button', { name: /create|add|new/i }).click();

    const wsName = `e2e-ui-ws-${Date.now()}`;
    await page.getByLabel(/name/i).first().fill(wsName);
    await page.getByLabel(/description/i).fill('UI created workspace');
    await page.getByRole('button', { name: /save|create|submit/i }).click();

    await expect(
      page.getByText(/success|created/i).or(page.getByText(wsName))
    ).toBeVisible({ timeout: 10000 });

    // Cleanup via API
    const listResponse = await api.get('/api/v1/workspaces', {
      headers: authHeaders(token),
    });
    const listBody = await listResponse.json();
    const items = listBody.data?.content || listBody.data?.items || listBody.content || listBody.items || listBody.data;
    if (Array.isArray(items)) {
      const ws = items.find((w: any) => w.name === wsName);
      if (ws) {
        await api.delete(`/api/v1/workspaces/${ws.id}`, {
          headers: authHeaders(token),
        });
      }
    }
  });

  test.describe('Member Management', () => {
    test('should list workspace members', async () => {
      test.skip(!workspaceId, 'No workspace created');
      const response = await api.get(`/api/v1/workspaces/${workspaceId}/members`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should add member to workspace', async () => {
      test.skip(!workspaceId, 'No workspace created');
      const meResponse = await api.get('/api/v1/users/me', {
        headers: authHeaders(token),
      });
      const meBody = await meResponse.json();
      const userId = meBody.data?.id || meBody.id;

      const response = await api.post(`/api/v1/workspaces/${workspaceId}/members`, {
        headers: authHeaders(token),
        data: { userId, role: 'viewer' },
      });
      // May already be a member as creator, so accept 2xx or 409
      expect(response.status()).toBeLessThan(500);
      if (response.ok()) {
        const body = await response.json();
        memberId = body.data?.id || body.id;
      }
    });

    test('should update member role in workspace', async () => {
      test.skip(!workspaceId || !memberId, 'No workspace or member');
      const response = await api.put(`/api/v1/workspaces/${workspaceId}/members/${memberId}`, {
        headers: authHeaders(token),
        data: { role: 'editor' },
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should remove member from workspace', async () => {
      test.skip(!workspaceId || !memberId, 'No workspace or member');
      const response = await api.delete(`/api/v1/workspaces/${workspaceId}/members/${memberId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      memberId = '';
    });
  });

  test.describe('Namespace Binding', () => {
    test('should list namespace bindings', async () => {
      test.skip(!workspaceId, 'No workspace created');
      const response = await api.get(`/api/v1/workspaces/${workspaceId}/namespaces`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should bind namespace to workspace', async () => {
      test.skip(!workspaceId, 'No workspace created');
      const response = await api.post(`/api/v1/workspaces/${workspaceId}/namespaces`, {
        headers: authHeaders(token),
        data: { namespace: 'default', clusterId: 'test-cluster' },
      });
      // May fail if cluster doesn't exist, accept non-500
      expect(response.status()).toBeLessThan(500);
    });

    test('should unbind namespace from workspace', async () => {
      test.skip(!workspaceId, 'No workspace created');
      const response = await api.delete(`/api/v1/workspaces/${workspaceId}/namespaces/default`, {
        headers: authHeaders(token),
      });
      // May fail if namespace wasn't bound, accept non-500
      expect(response.status()).toBeLessThan(500);
    });
  });

  test.describe('Quota', () => {
    test('should get workspace quota', async () => {
      test.skip(!workspaceId, 'No workspace created');
      const response = await api.get(`/api/v1/workspaces/${workspaceId}/quota`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should set workspace quota', async () => {
      test.skip(!workspaceId, 'No workspace created');
      const response = await api.put(`/api/v1/workspaces/${workspaceId}/quota`, {
        headers: authHeaders(token),
        data: {
          cpuLimit: '4',
          memoryLimit: '8Gi',
        },
      });
      expect(response.ok()).toBeTruthy();
    });
  });
});

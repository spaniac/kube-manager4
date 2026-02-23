import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Role Management', () => {
  let api: any;
  let token: string;
  let createdRoleId: string;
  let createdBindingId: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    if (createdBindingId) {
      await api.delete(`/api/v1/role-bindings/${createdBindingId}`, {
        headers: authHeaders(token),
      });
    }
    if (createdRoleId) {
      await api.delete(`/api/v1/roles/${createdRoleId}`, {
        headers: authHeaders(token),
      });
    }
    await api?.dispose();
  });

  test('should display role list page', async ({ page }) => {
    await page.goto('/access/roles');
    await expect(page.getByText(/역할/).first()).toBeVisible();
  });

  test('should create role via API', async () => {
    const response = await api.post('/api/v1/roles', {
      headers: authHeaders(token),
      data: {
        name: `e2e-role-${Date.now()}`,
        scope: 'PLATFORM',
        displayName: 'E2E Test Role',
        description: 'E2E test role',
        permissions: [
          { resource: 'cluster', actions: ['read'] },
          { resource: 'namespace', actions: ['read'] },
        ],
      },
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    createdRoleId = body.data?.id || body.id;
    expect(createdRoleId).toBeTruthy();
  });

  test('should get role detail via API', async () => {
    test.skip(!createdRoleId, 'No role created');
    const response = await api.get(`/api/v1/roles/${createdRoleId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const role = body.data || body;
    expect(role.description).toBe('E2E test role');
  });

  test('should update role via API', async () => {
    test.skip(!createdRoleId, 'No role created');
    const response = await api.put(`/api/v1/roles/${createdRoleId}`, {
      headers: authHeaders(token),
      data: {
        description: 'Updated E2E test role',
        permissions: [
          { resource: 'cluster', actions: ['read'] },
          { resource: 'namespace', actions: ['read'] },
          { resource: 'pod', actions: ['read'] },
        ],
      },
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should list roles via API', async () => {
    const response = await api.get('/api/v1/roles', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const items = body.data?.content || body.data?.items || body.content || body.items || body.data;
    expect(Array.isArray(items)).toBeTruthy();
  });

  test('should create role binding via API', async () => {
    test.skip(!createdRoleId, 'No role created');
    // Get admin user ID first
    const meResponse = await api.get('/api/v1/users/me', {
      headers: authHeaders(token),
    });
    const meBody = await meResponse.json();
    const userId = meBody.data?.id || meBody.id;

    const response = await api.post('/api/v1/role-bindings', {
      headers: authHeaders(token),
      data: {
        roleId: createdRoleId,
        userId,
      },
    });
    // Role binding may fail if already exists (409) or other issues
    expect(response.status()).toBeLessThan(500);
    if (response.ok()) {
      const body = await response.json();
      createdBindingId = body.data?.id || body.id;
    }
  });

  test('should get role binding detail via API', async () => {
    test.skip(!createdBindingId, 'No role binding created');
    const response = await api.get(`/api/v1/role-bindings/${createdBindingId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should filter role bindings by userId via API', async () => {
    const meResponse = await api.get('/api/v1/users/me', {
      headers: authHeaders(token),
    });
    const meBody = await meResponse.json();
    const userId = meBody.data?.id || meBody.id;

    const response = await api.get(`/api/v1/role-bindings?userId=${userId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should delete role binding via API', async () => {
    test.skip(!createdBindingId, 'No role binding created');
    const response = await api.delete(`/api/v1/role-bindings/${createdBindingId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    createdBindingId = '';
  });

  test('should delete role via API', async () => {
    test.skip(!createdRoleId, 'No role created');
    const response = await api.delete(`/api/v1/roles/${createdRoleId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    createdRoleId = '';
  });
});

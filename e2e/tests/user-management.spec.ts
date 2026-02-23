import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('User Management', () => {
  let api: any;
  let token: string;
  let createdUserId: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    // Cleanup created user if it exists
    if (createdUserId) {
      await api.delete(`/api/v1/users/${createdUserId}`, {
        headers: authHeaders(token),
      });
    }
    await api?.dispose();
  });

  test('should display user list page', async ({ page }) => {
    await page.goto('/access-control/users');
    await expect(page.getByText(/user/i).first()).toBeVisible();
  });

  test('should create user via API', async () => {
    const response = await api.post('/api/v1/users', {
      headers: authHeaders(token),
      data: {
        email: `e2e-test-${Date.now()}@example.com`,
        name: 'E2E Test User',
        password: 'TestPass123!@#',
      },
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    createdUserId = body.data?.id || body.id;
    expect(createdUserId).toBeTruthy();
  });

  test('should get user detail via API', async () => {
    test.skip(!createdUserId, 'No user created');
    const response = await api.get(`/api/v1/users/${createdUserId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const user = body.data || body;
    expect(user.name).toBe('E2E Test User');
  });

  test('should update user via API', async () => {
    test.skip(!createdUserId, 'No user created');
    const response = await api.put(`/api/v1/users/${createdUserId}`, {
      headers: authHeaders(token),
      data: { name: 'Updated E2E User' },
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should get user permissions via API', async () => {
    test.skip(!createdUserId, 'No user created');
    const response = await api.get(`/api/v1/users/${createdUserId}/permissions`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should get paginated user list via API', async () => {
    const response = await api.get('/api/v1/users?page=0&size=10', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const items = body.data?.content || body.data?.items || body.content || body.items || body.data;
    expect(Array.isArray(items)).toBeTruthy();
  });

  test('should delete user via API', async () => {
    test.skip(!createdUserId, 'No user created');
    const response = await api.delete(`/api/v1/users/${createdUserId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    createdUserId = ''; // Clear so afterAll doesn't try to delete again
  });

  test('should create user via UI form flow', async ({ page }) => {
    await page.goto('/access-control/users');
    await page.getByRole('button', { name: /create|add|new/i }).click();

    const uniqueEmail = `e2e-ui-${Date.now()}@example.com`;
    await page.getByLabel(/email/i).fill(uniqueEmail);
    await page.getByLabel(/name/i).first().fill('UI Created User');
    await page.getByLabel(/password/i).first().fill('TestPass123!@#');

    await page.getByRole('button', { name: /save|create|submit/i }).click();

    // Verify user appears in the list or success message
    await expect(
      page.getByText(/success|created/i).or(page.getByText(uniqueEmail))
    ).toBeVisible({ timeout: 10000 });

    // Cleanup: delete via API
    const listResponse = await api.get('/api/v1/users?page=0&size=100', {
      headers: authHeaders(token),
    });
    const listBody = await listResponse.json();
    const items = listBody.data?.content || listBody.data?.items || listBody.content || listBody.items || listBody.data;
    if (Array.isArray(items)) {
      const user = items.find((u: any) => u.email === uniqueEmail);
      if (user) {
        await api.delete(`/api/v1/users/${user.id}`, {
          headers: authHeaders(token),
        });
      }
    }
  });
});

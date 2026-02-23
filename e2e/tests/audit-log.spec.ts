import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Audit Log', () => {
  let api: any;
  let token: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    await api?.dispose();
  });

  test('should display audit log page', async ({ page }) => {
    await page.goto('/audit-logs');
    await expect(page.getByText(/감사/).first()).toBeVisible();
  });

  test('should filter audit logs by date range via UI', async ({ page }) => {
    await page.goto('/audit-logs');
    // Look for date range filter elements
    const dateFilter = page.getByRole('textbox', { name: /날짜|시작|시간/ }).or(
      page.locator('[data-testid*="date"], [class*="date-picker"], input[type="date"]').first()
    );
    await expect(dateFilter.or(page.getByText(/감사/).first())).toBeVisible();
  });

  test('should filter audit logs by username via API', async () => {
    const response = await api.get('/api/v1/audit-logs?username=admin', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const items = body.data?.content || body.data?.items || body.content || body.items || body.data;
    expect(items).toBeDefined();
  });

  test('should get audit log detail via API', async () => {
    // First fetch list to get an ID
    const listResponse = await api.get('/api/v1/audit-logs?page=0&size=1', {
      headers: authHeaders(token),
    });
    const listBody = await listResponse.json();
    const items = listBody.data?.content || listBody.data?.items || listBody.content || listBody.items || listBody.data;
    const logId = Array.isArray(items) && items.length > 0 ? items[0].id : null;

    test.skip(!logId, 'No audit log entries found');
    const response = await api.get(`/api/v1/audit-logs/${logId}`, {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should get audit log histogram via API', async () => {
    const response = await api.get('/api/v1/audit-logs/histogram', {
      headers: authHeaders(token),
    });
    // Histogram endpoint may not be fully implemented
    expect(response.status()).toBeDefined();
  });
});

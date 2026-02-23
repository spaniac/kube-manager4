import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('App Store', () => {
  let api: any;
  let token: string;
  let chartRepoId: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    if (chartRepoId) {
      await api.delete(`/api/v1/chart-repositories/${chartRepoId}`, {
        headers: authHeaders(token),
      });
    }
    await api?.dispose();
  });

  test.describe('Catalog', () => {
    test('should display catalog page', async ({ page }) => {
      await page.goto('/appstore');
      await expect(page.getByText(/app|catalog|store/i).first()).toBeVisible();
    });

    test('should display app detail page', async ({ page }) => {
      await page.goto('/appstore');
      // Click on the first app if any exist
      const appLink = page.getByRole('link').filter({ hasText: /.+/ }).first();
      const hasApps = await appLink.isVisible().catch(() => false);
      test.skip(!hasApps, 'No apps in catalog');
      await appLink.click();
      await expect(page.getByText(/version|description|install/i).first()).toBeVisible();
    });

    test('should get app versions via API', async () => {
      const listResp = await api.get('/api/v1/apps?page=0&size=1', {
        headers: authHeaders(token),
      });
      const listBody = await listResp.json();
      const items = listBody.data?.content || listBody.data?.items || listBody.content || listBody.items || listBody.data;
      const appId = Array.isArray(items) && items.length > 0 ? items[0].id : null;

      test.skip(!appId, 'No apps available');
      const response = await api.get(`/api/v1/apps/${appId}/versions`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should list categories via API', async () => {
      const response = await api.get('/api/v1/apps/categories', {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });
  });

  test.describe('Chart Repositories', () => {
    test('should display chart repository list page', async ({ page }) => {
      await page.goto('/appstore/repositories');
      await expect(page.getByText(/repositor|chart/i).first()).toBeVisible();
    });

    test('should create chart repository via API', async () => {
      const response = await api.post('/api/v1/chart-repositories', {
        headers: authHeaders(token),
        data: {
          name: `e2e-chart-repo-${Date.now()}`,
          url: 'https://charts.bitnami.com/bitnami',
          type: 'helm',
        },
      });
      expect(response.ok()).toBeTruthy();
      const body = await response.json();
      chartRepoId = body.data?.id || body.id;
      expect(chartRepoId).toBeTruthy();
    });

    test('should sync chart repository via API', async () => {
      test.skip(!chartRepoId, 'No chart repository created');
      const response = await api.post(`/api/v1/chart-repositories/${chartRepoId}/sync`, {
        headers: authHeaders(token),
      });
      // Sync may take time or fail if URL unreachable, accept non-500
      expect(response.status()).toBeLessThan(500);
    });

    test('should delete chart repository via API', async () => {
      test.skip(!chartRepoId, 'No chart repository created');
      const response = await api.delete(`/api/v1/chart-repositories/${chartRepoId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      chartRepoId = '';
    });
  });

  test.describe('Releases', () => {
    test('should display releases list page', async ({ page }) => {
      await page.goto('/appstore/releases');
      await expect(page.getByText(/release|installed/i).first()).toBeVisible();
    });
  });
});

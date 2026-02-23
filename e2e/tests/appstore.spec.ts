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
      await api.delete(`/api/v1/appstore/repositories/${chartRepoId}`, {
        headers: authHeaders(token),
      });
    }
    await api?.dispose();
  });

  test.describe('Catalog', () => {
    test('should display catalog page', async ({ page }) => {
      await page.goto('/appstore');
      await expect(page.getByText(/앱|카탈로그|스토어/).first()).toBeVisible();
    });

    test('should display app detail page', async ({ page }) => {
      await page.goto('/appstore');
      // Wait for catalog to load, then check for app cards/links
      await page.waitForTimeout(2000);
      const appCards = page.locator('main a[href*="/appstore/"], main [data-testid*="app"]');
      const count = await appCards.count();
      test.skip(count === 0, 'No apps in catalog');
      await appCards.first().click();
      await expect(page.getByText(/버전|설명|설치/).first()).toBeVisible({ timeout: 5000 });
    });

    test('should get app versions via API', async () => {
      const listResp = await api.get('/api/v1/appstore/catalog?page=0&size=1', {
        headers: authHeaders(token),
      });
      const listBody = await listResp.json();
      const items = listBody.data?.content || listBody.data?.items || listBody.content || listBody.items || listBody.data;
      const appId = Array.isArray(items) && items.length > 0 ? items[0].id : null;

      test.skip(!appId, 'No apps available');
      const response = await api.get(`/api/v1/appstore/catalog/${appId}/versions`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });

    test('should list categories via API', async () => {
      const response = await api.get('/api/v1/appstore/categories', {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
    });
  });

  test.describe('Chart Repositories', () => {
    test('should display chart repository list page', async ({ page }) => {
      await page.goto('/appstore/repositories');
      await expect(page.getByText(/저장소|차트/).first()).toBeVisible();
    });

    test('should create chart repository via API', async () => {
      const response = await api.post('/api/v1/appstore/repositories', {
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
      const response = await api.post(`/api/v1/appstore/repositories/${chartRepoId}/sync`, {
        headers: authHeaders(token),
      });
      // Sync may take time or fail if URL unreachable, accept non-500
      expect(response.status()).toBeLessThan(500);
    });

    test('should delete chart repository via API', async () => {
      test.skip(!chartRepoId, 'No chart repository created');
      const response = await api.delete(`/api/v1/appstore/repositories/${chartRepoId}`, {
        headers: authHeaders(token),
      });
      expect(response.ok()).toBeTruthy();
      chartRepoId = '';
    });
  });

  test.describe('Releases', () => {
    test('should display releases list page', async ({ page }) => {
      await page.goto('/appstore/releases');
      await expect(page.getByText(/릴리스|설치된/).first()).toBeVisible();
    });
  });
});

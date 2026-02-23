import { test, expect } from '@playwright/test';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Storage Resources - UI', () => {
  test('should display persistent volume list page', async ({ page }) => {
    await page.goto('/storage/persistent-volumes');
    await expect(page.getByText(/영구 볼륨/).first()).toBeVisible();
  });

  test('should display persistent volume claim list page', async ({ page }) => {
    await page.goto('/storage/persistent-volume-claims');
    await expect(page.getByText(/영구 볼륨 클레임/).first()).toBeVisible();
  });

  test('should display storage class list page', async ({ page }) => {
    await page.goto('/storage/storage-classes');
    await expect(page.getByText(/스토리지 클래스/).first()).toBeVisible();
  });
});

test.describe('Storage Resources - API', () => {
  let api: any;
  let token: string;
  let clusterId: string;

  test.beforeAll(async () => {
    try {
      const result = await registerTestCluster();
      api = result.api;
      token = result.token;
      clusterId = result.clusterId;
    } catch (e) {
      const ctx = await createApiContext();
      api = ctx.api;
      token = ctx.token;
    }
  });

  test.afterAll(async () => {
    if (clusterId) {
      await deleteTestCluster(api, token, clusterId);
    }
    await api?.dispose();
  });

  test('should list cluster roles via API', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.get(
      `/api/v1/clusters/${clusterId}/k8s/cluster-roles`,
      { headers: authHeaders(token) }
    );
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    expect(body.data).toBeDefined();
  });
});

import { test, expect } from '@playwright/test';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';
import { authHeaders } from './helpers/api.helper';

let api: any;
let token: string;
let clusterId: string;

test.beforeAll(async () => {
  const result = await registerTestCluster();
  api = result.api;
  token = result.token;
  clusterId = result.clusterId;
});

test.afterAll(async () => {
  if (clusterId) {
    await deleteTestCluster(api, token, clusterId);
  }
  await api?.dispose();
});

test.describe('Storage Resources - UI', () => {
  test('should display persistent volume list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/persistentvolumes`);
    await expect(page.getByText(/persistent.?volume/i).first()).toBeVisible();
  });

  test('should display persistent volume claim list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/persistentvolumeclaims`);
    await expect(page.getByText(/persistent.?volume.?claim|pvc/i).first()).toBeVisible();
  });

  test('should display storage class list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/storageclasses`);
    await expect(page.getByText(/storage.?class/i).first()).toBeVisible();
  });
});

test.describe('Storage Resources - API', () => {
  test('should list cluster roles via API', async () => {
    const response = await api.get(
      `/api/v1/clusters/${clusterId}/k8s/clusterroles`,
      { headers: authHeaders(token) }
    );
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    expect(body.data).toBeDefined();
  });
});

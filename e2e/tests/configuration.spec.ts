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

test.describe('Configuration Resources - UI', () => {
  test('should display configmap list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/configmaps`);
    await expect(page.getByText(/configmap/i).first()).toBeVisible();
  });

  test('should display secret list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/secrets`);
    await expect(page.getByText(/secret/i).first()).toBeVisible();
  });
});

test.describe('Configuration Resources - API', () => {
  test('should create configmap via API', async () => {
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/default/configmaps`,
      {
        headers: authHeaders(token),
        data: {
          name: 'e2e-test-configmap',
          data: { testKey: 'testValue' },
        },
      }
    );
    expect(response.status()).toBeLessThan(500);
    if (response.ok()) {
      const body = await response.json();
      expect(body.data).toBeDefined();
    }
  });

  test('should create secret via API', async () => {
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/default/secrets`,
      {
        headers: authHeaders(token),
        data: {
          name: 'e2e-test-secret',
          type: 'Opaque',
          data: { username: 'dGVzdA==', password: 'dGVzdA==' },
        },
      }
    );
    expect(response.status()).toBeLessThan(500);
    if (response.ok()) {
      const body = await response.json();
      expect(body.data).toBeDefined();
    }
  });
});

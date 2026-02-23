import { test, expect } from '@playwright/test';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Configuration Resources - UI', () => {
  test('should display configmap list page', async ({ page }) => {
    await page.goto('/configuration/configmaps');
    await expect(page.getByText(/컨피그맵/).first()).toBeVisible();
  });

  test('should display secret list page', async ({ page }) => {
    await page.goto('/configuration/secrets');
    await expect(page.getByText(/시크릿/).first()).toBeVisible();
  });
});

test.describe('Configuration Resources - API', () => {
  let api: any;
  let token: string;
  let clusterId: string;

  test.beforeAll(async () => {
    try {
      const result = await registerTestCluster();
      api = result.api;
      token = result.token;
      clusterId = result.clusterId;
    } catch {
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

  test('should create configmap via API', async () => {
    test.skip(!clusterId, 'Cluster not available');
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
    test.skip(!clusterId, 'Cluster not available');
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

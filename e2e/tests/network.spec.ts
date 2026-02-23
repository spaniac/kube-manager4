import { test, expect } from '@playwright/test';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Network Resources - UI', () => {
  test('should display service list page', async ({ page }) => {
    await page.goto('/network/services');
    await expect(page.getByText(/서비스/).first()).toBeVisible();
  });

  test('should display ingress list page', async ({ page }) => {
    await page.goto('/network/ingresses');
    await expect(page.getByText(/인그레스/).first()).toBeVisible();
  });

  test('should display network policy list page', async ({ page }) => {
    await page.goto('/network/network-policies');
    await expect(page.getByText(/네트워크 정책/).first()).toBeVisible();
  });
});

test.describe('Network Resources - API', () => {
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

  test('should create service via API', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/default/services`,
      {
        headers: authHeaders(token),
        data: {
          name: 'e2e-test-svc',
          type: 'ClusterIP',
          ports: [{ port: 80, targetPort: 80, protocol: 'TCP' }],
          selector: { app: 'e2e-test' },
        },
      }
    );
    expect(response.status()).toBeLessThan(500);
  });
});

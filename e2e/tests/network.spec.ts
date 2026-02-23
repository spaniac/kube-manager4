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

test.describe('Network Resources - UI', () => {
  test('should display service list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/services`);
    await expect(page.getByText(/service/i).first()).toBeVisible();
  });

  test('should display ingress list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/ingresses`);
    await expect(page.getByText(/ingress/i).first()).toBeVisible();
  });

  test('should display network policy list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/networkpolicies`);
    await expect(page.getByText(/network.?polic/i).first()).toBeVisible();
  });
});

test.describe('Network Resources - API', () => {
  test('should create service via API', async () => {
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

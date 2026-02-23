import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';

test.describe('Cluster Management - UI', () => {
  test('should navigate to clusters page', async ({ page }) => {
    await page.goto('/clusters');
    await expect(page.getByRole('heading', { name: /cluster/i })).toBeVisible();
  });

  test('should show register cluster button', async ({ page }) => {
    await page.goto('/clusters');
    await expect(
      page.getByRole('button', { name: /register|add|new/i })
    ).toBeVisible();
  });

  test('should open cluster registration form', async ({ page }) => {
    await page.goto('/clusters');
    await page.getByRole('button', { name: /register|add|new/i }).click();
    await expect(page.getByLabel(/name/i).first()).toBeVisible();
    await expect(page.getByLabel(/kubeconfig/i)).toBeVisible();
  });

  test('should show empty state or list when on clusters page', async ({ page }) => {
    await page.goto('/clusters');
    const content = page.locator('main');
    await expect(content).toBeVisible();
  });
});

test.describe('Cluster Management - API', () => {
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

  test('should register cluster via API', async () => {
    expect(clusterId).toBeTruthy();
  });

  test('should list clusters', async () => {
    const response = await api.get('/api/v1/clusters', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    expect(body.data).toBeDefined();
    expect(Array.isArray(body.data)).toBeTruthy();
    expect(body.data.length).toBeGreaterThan(0);
  });

  test('should get cluster summary', async () => {
    const response = await api.get('/api/v1/clusters/summary', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    expect(body.data).toBeDefined();
  });

  test('should get cluster detail via UI navigation', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}`);
    await expect(page.locator('main')).toBeVisible();
    await expect(page.getByText(/e2e-test-cluster|cluster/i).first()).toBeVisible();
  });

  test('should update cluster', async () => {
    const response = await api.put(`/api/v1/clusters/${clusterId}`, {
      headers: authHeaders(token),
      data: {
        name: 'e2e-test-cluster-updated',
        description: 'Updated E2E test cluster',
      },
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const name = body.data?.name || body.name;
    expect(name).toBe('e2e-test-cluster-updated');
  });

  test('should trigger health check', async () => {
    const response = await api.post(`/api/v1/clusters/${clusterId}/health-check`, {
      headers: authHeaders(token),
    });
    expect(response.status()).toBeLessThan(500);
  });

  test('should delete cluster via API', async () => {
    const { api: tempApi, token: tempToken } = await createApiContext();
    const fs = await import('fs');
    const kubeconfigPath = process.env.KUBECONFIG || `${process.env.HOME}/.kube/config`;
    const kubeconfig = fs.readFileSync(kubeconfigPath, 'utf-8');

    const createRes = await tempApi.post('/api/v1/clusters', {
      headers: authHeaders(tempToken),
      data: {
        name: 'e2e-delete-test-cluster',
        description: 'Cluster to be deleted',
        kubeconfig,
      },
    });
    const createBody = await createRes.json();
    const tempClusterId = createBody.data?.id || createBody.id;

    const deleteRes = await tempApi.delete(`/api/v1/clusters/${tempClusterId}`, {
      headers: authHeaders(tempToken),
    });
    expect(deleteRes.ok()).toBeTruthy();
    await tempApi.dispose();
  });
});

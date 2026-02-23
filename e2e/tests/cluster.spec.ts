import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';


test.describe('Cluster Management - UI', () => {
  test('should navigate to clusters page', async ({ page }) => {
    await page.goto('/clusters');
    await expect(page.getByRole('heading', { name: /클러스터/ })).toBeVisible();
  });

  test('should show register cluster button', async ({ page }) => {
    await page.goto('/clusters');
    await expect(
      page.getByRole('button', { name: /등록|추가|생성/ }).or(page.getByRole('link', { name: /등록|추가|생성/ }))
    ).toBeVisible();
  });

  test('should open cluster registration form', async ({ page }) => {
    await page.goto('/clusters');
    await page.getByRole('button', { name: /등록|추가|생성/ }).or(page.getByRole('link', { name: /등록|추가|생성/ })).click();
    await expect(page.getByLabel(/이름/).first()).toBeVisible();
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

  test('should register cluster via API', async () => {
    test.skip(!clusterId, 'Cluster registration failed - kubeconfig may not be accessible');
    expect(clusterId).toBeTruthy();
  });

  test('should list clusters', async () => {
    test.skip(!clusterId, 'Cluster registration failed - kubeconfig may not be accessible');
    const response = await api.get('/api/v1/clusters', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const items = body.data?.content || body.data;
    expect(items).toBeDefined();
    expect(Array.isArray(items)).toBeTruthy();
    expect(items.length).toBeGreaterThan(0);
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
    test.skip(!clusterId, 'Cluster registration failed - kubeconfig may not be accessible');
    await page.goto(`/clusters/${clusterId}`);
    await expect(page.locator('main')).toBeVisible();
    await expect(page.getByText(/e2e-test-cluster|클러스터/).first()).toBeVisible();
  });

  test('should update cluster', async () => {
    test.skip(!clusterId, 'Cluster registration failed - kubeconfig may not be accessible');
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
    test.skip(!clusterId, 'Cluster registration failed - kubeconfig may not be accessible');
    const response = await api.post(`/api/v1/clusters/${clusterId}/health-check`, {
      headers: authHeaders(token),
    });
    expect(response.status()).toBeLessThan(500);
  });

  test('should delete cluster via API', async () => {
    test.skip(!clusterId, 'Cluster registration not available');
    const { api: tempApi, token: tempToken } = await createApiContext();
    try {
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
      if (createRes.ok()) {
        const createBody = await createRes.json();
        const tempClusterId = createBody.data?.id || createBody.id;
        if (tempClusterId) {
          const deleteRes = await tempApi.delete(`/api/v1/clusters/${tempClusterId}`, {
            headers: authHeaders(tempToken),
          });
          expect(deleteRes.ok()).toBeTruthy();
        }
      } else {
        // Creation failed (kubeconfig issue), skip the delete assertion
        expect(createRes.status()).toBeLessThan(500);
      }
    } finally {
      await tempApi.dispose();
    }
  });
});

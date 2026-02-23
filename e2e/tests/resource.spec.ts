import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';

test.describe('Resource Management - UI', () => {
  test('should navigate to dashboard', async ({ page }) => {
    await page.goto('/');
    await expect(page.getByText(/대시보드/).first()).toBeVisible();
  });

  test('should show sidebar navigation with resource categories', async ({ page }) => {
    await page.goto('/');
    const sidebar = page.locator('nav, aside, [role="navigation"]').first();
    await expect(sidebar).toBeVisible();
    await expect(page.getByText(/워크로드/).first()).toBeVisible();
  });

  test('should navigate to workloads page via sidebar', async ({ page }) => {
    await page.goto('/');
    // Click on workloads nav group to expand it
    await page.getByText(/워크로드/).first().click();
    await page.getByRole('link', { name: /디플로이먼트/ }).first().click();
    await expect(page).toHaveURL(/\/workloads\/deployments/);
  });

  test('should show access control page for admin', async ({ page }) => {
    await page.goto('/access/users');
    await expect(page.getByText(/사용자/).first()).toBeVisible();
  });
});

test.describe('Resource Management - API', () => {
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

  test('should list namespaces', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.get(
      `/api/v1/clusters/${clusterId}/k8s/namespaces`,
      { headers: authHeaders(token) }
    );
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    expect(body.data).toBeDefined();
  });

  test('should create namespace', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/namespaces`,
      {
        headers: authHeaders(token),
        data: { name: 'e2e-test-ns' },
      }
    );
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    expect(body.data).toBeDefined();
  });

  test('should apply YAML resource', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const yaml = `
apiVersion: v1
kind: ConfigMap
metadata:
  name: e2e-test-configmap
  namespace: default
data:
  key: value
`;
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/apply`,
      {
        headers: authHeaders(token),
        data: { yaml },
      }
    );
    expect(response.ok()).toBeTruthy();
  });

  test('should dry-run YAML resource', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const yaml = `
apiVersion: v1
kind: ConfigMap
metadata:
  name: e2e-dryrun-configmap
  namespace: default
data:
  key: value
`;
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/dry-run`,
      {
        headers: authHeaders(token),
        data: { yaml },
      }
    );
    expect(response.ok()).toBeTruthy();
  });

  test('should delete a resource', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.delete(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/default/configmaps/e2e-test-configmap`,
      { headers: authHeaders(token) }
    );
    expect(response.status()).toBeLessThan(500);
  });

  test('should perform access review', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/access-review`,
      {
        headers: authHeaders(token),
        data: {
          namespace: 'default',
          verb: 'get',
          resource: 'pods',
        },
      }
    );
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    expect(body.data).toBeDefined();
  });
});

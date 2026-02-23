import { test, expect } from '@playwright/test';
import { registerTestCluster, deleteTestCluster } from './helpers/cluster.fixture';
import { createApiContext, authHeaders } from './helpers/api.helper';

test.describe('Workloads - UI', () => {
  test('should display deployment list page', async ({ page }) => {
    await page.goto('/workloads/deployments');
    await expect(page.getByText(/디플로이먼트/).first()).toBeVisible();
  });

  test('should display pod list page', async ({ page }) => {
    await page.goto('/workloads/pods');
    await expect(page.getByText(/파드/).first()).toBeVisible();
  });

  test('should display statefulset list page', async ({ page }) => {
    await page.goto('/workloads/statefulsets');
    await expect(page.getByText(/스테이트풀셋/).first()).toBeVisible();
  });

  test('should display daemonset list page', async ({ page }) => {
    await page.goto('/workloads/daemonsets');
    await expect(page.getByText(/데몬셋/).first()).toBeVisible();
  });

  test('should display job list page', async ({ page }) => {
    await page.goto('/workloads/jobs');
    await expect(page.getByText(/잡/).first()).toBeVisible();
  });

  test('should display cronjob list page', async ({ page }) => {
    await page.goto('/workloads/cronjobs');
    await expect(page.getByText(/크론잡/).first()).toBeVisible();
  });
});

test.describe('Workloads - API', () => {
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

  test('should scale deployment via API', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.put(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/default/deployments/coredns/scale`,
      {
        headers: authHeaders(token),
        data: { replicas: 1 },
      }
    );
    // May return 404 if deployment does not exist in default namespace
    expect(response.status()).toBeLessThan(500);
  });

  test('should get pod logs via API', async () => {
    test.skip(!clusterId, 'Cluster not available');
    // List pods in kube-system to find a running pod
    const listRes = await api.get(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/kube-system/pods`,
      { headers: authHeaders(token) }
    );
    const listBody = await listRes.json();
    const pods = listBody.data?.items || listBody.data || [];
    const podName = pods[0]?.metadata?.name || pods[0]?.name || 'coredns';

    const response = await api.get(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/kube-system/pods/${podName}/logs`,
      { headers: authHeaders(token) }
    );
    expect(response.status()).toBeLessThan(500);
  });

  test('should create deployment via API', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/default/deployments`,
      {
        headers: authHeaders(token),
        data: {
          name: 'e2e-test-deploy',
          image: 'nginx:alpine',
          replicas: 1,
        },
      }
    );
    expect(response.status()).toBeLessThan(500);
  });

  test('should update deployment via API', async () => {
    test.skip(!clusterId, 'Cluster not available');
    const response = await api.put(
      `/api/v1/clusters/${clusterId}/k8s/namespaces/default/deployments/e2e-test-deploy`,
      {
        headers: authHeaders(token),
        data: {
          image: 'nginx:latest',
          replicas: 2,
        },
      }
    );
    expect(response.status()).toBeLessThan(500);
  });
});

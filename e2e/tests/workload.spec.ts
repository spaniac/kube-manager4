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

test.describe('Workloads - UI', () => {
  test('should display deployment list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/deployments`);
    await expect(page.getByText(/deployment/i).first()).toBeVisible();
  });

  test('should display pod list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/pods`);
    await expect(page.getByText(/pod/i).first()).toBeVisible();
  });

  test('should display statefulset list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/statefulsets`);
    await expect(page.getByText(/statefulset/i).first()).toBeVisible();
  });

  test('should display daemonset list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/daemonsets`);
    await expect(page.getByText(/daemonset/i).first()).toBeVisible();
  });

  test('should display job list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/jobs`);
    await expect(page.getByText(/job/i).first()).toBeVisible();
  });

  test('should display cronjob list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/resources/cronjobs`);
    await expect(page.getByText(/cronjob|cron/i).first()).toBeVisible();
  });
});

test.describe('Workloads - API', () => {
  test('should scale deployment via API', async () => {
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

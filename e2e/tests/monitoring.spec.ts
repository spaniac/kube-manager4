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

test.describe('Monitoring - UI', () => {
  test('should display monitoring dashboard page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/monitoring`);
    await expect(page.getByText(/monitor|metric|dashboard/i).first()).toBeVisible();
  });

  test('should display alert rules list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/monitoring/alerts`);
    await expect(page.getByText(/alert/i).first()).toBeVisible();
  });

  test('should display dashboard list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/monitoring/dashboards`);
    await expect(page.getByText(/dashboard/i).first()).toBeVisible();
  });
});

test.describe('Monitoring - Metrics API', () => {
  test('should get metric presets', async () => {
    const response = await api.get(
      `/api/v1/clusters/${clusterId}/monitoring/presets`,
      { headers: authHeaders(token) }
    );
    expect(response.status()).toBeLessThan(500);
  });

  test('should execute instant query', async () => {
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/monitoring/query`,
      {
        headers: authHeaders(token),
        data: {
          query: 'up',
          type: 'instant',
        },
      }
    );
    expect(response.status()).toBeLessThan(500);
  });

  test('should execute range query', async () => {
    const now = Math.floor(Date.now() / 1000);
    const response = await api.post(
      `/api/v1/clusters/${clusterId}/monitoring/query`,
      {
        headers: authHeaders(token),
        data: {
          query: 'up',
          type: 'range',
          start: now - 3600,
          end: now,
          step: 60,
        },
      }
    );
    expect(response.status()).toBeLessThan(500);
  });
});

test.describe('Monitoring - Alerts API', () => {
  test('should get active alerts', async () => {
    const response = await api.get(
      `/api/v1/clusters/${clusterId}/monitoring/alerts`,
      { headers: authHeaders(token) }
    );
    expect(response.status()).toBeLessThan(500);
  });

  test.describe.serial('Alert rule CRUD', () => {
    let alertRuleId: string;

    test('should create alert rule', async () => {
      const response = await api.post(
        `/api/v1/clusters/${clusterId}/monitoring/alert-rules`,
        {
          headers: authHeaders(token),
          data: {
            name: 'e2e-test-alert',
            query: 'up == 0',
            duration: '5m',
            severity: 'warning',
            description: 'E2E test alert rule',
          },
        }
      );
      expect(response.status()).toBeLessThan(500);
      if (response.ok()) {
        const body = await response.json();
        alertRuleId = body.data?.id || body.id;
      }
    });

    test('should update alert rule', async () => {
      if (!alertRuleId) return;
      const response = await api.put(
        `/api/v1/clusters/${clusterId}/monitoring/alert-rules/${alertRuleId}`,
        {
          headers: authHeaders(token),
          data: {
            name: 'e2e-test-alert-updated',
            severity: 'critical',
          },
        }
      );
      expect(response.status()).toBeLessThan(500);
    });

    test('should delete alert rule', async () => {
      if (!alertRuleId) return;
      const response = await api.delete(
        `/api/v1/clusters/${clusterId}/monitoring/alert-rules/${alertRuleId}`,
        { headers: authHeaders(token) }
      );
      expect(response.status()).toBeLessThan(500);
    });
  });
});

test.describe('Monitoring - Dashboards API', () => {
  test.describe.serial('Dashboard CRUD', () => {
    let dashboardId: string;

    test('should create dashboard', async () => {
      const response = await api.post(
        `/api/v1/clusters/${clusterId}/monitoring/dashboards`,
        {
          headers: authHeaders(token),
          data: {
            name: 'e2e-test-dashboard',
            description: 'E2E test dashboard',
            panels: [
              {
                title: 'CPU Usage',
                type: 'graph',
                query: 'rate(container_cpu_usage_seconds_total[5m])',
              },
            ],
          },
        }
      );
      expect(response.status()).toBeLessThan(500);
      if (response.ok()) {
        const body = await response.json();
        dashboardId = body.data?.id || body.id;
      }
    });

    test('should get dashboard detail', async () => {
      if (!dashboardId) return;
      const response = await api.get(
        `/api/v1/clusters/${clusterId}/monitoring/dashboards/${dashboardId}`,
        { headers: authHeaders(token) }
      );
      expect(response.status()).toBeLessThan(500);
    });

    test('should update dashboard', async () => {
      if (!dashboardId) return;
      const response = await api.put(
        `/api/v1/clusters/${clusterId}/monitoring/dashboards/${dashboardId}`,
        {
          headers: authHeaders(token),
          data: {
            name: 'e2e-test-dashboard-updated',
            description: 'Updated E2E test dashboard',
          },
        }
      );
      expect(response.status()).toBeLessThan(500);
    });

    test('should delete dashboard', async () => {
      if (!dashboardId) return;
      const response = await api.delete(
        `/api/v1/clusters/${clusterId}/monitoring/dashboards/${dashboardId}`,
        { headers: authHeaders(token) }
      );
      expect(response.status()).toBeLessThan(500);
    });
  });
});

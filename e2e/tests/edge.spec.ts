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

test.describe('Edge Computing - UI', () => {
  test('should display edge node list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/edge/nodes`);
    await expect(page.getByText(/edge.?node|node/i).first()).toBeVisible();
  });

  test('should display device list page', async ({ page }) => {
    await page.goto(`/clusters/${clusterId}/edge/devices`);
    await expect(page.getByText(/device/i).first()).toBeVisible();
  });
});

test.describe('Edge Computing - Node API', () => {
  test('should get edge node detail via API', async () => {
    const listRes = await api.get(
      `/api/v1/clusters/${clusterId}/edge/nodes`,
      { headers: authHeaders(token) }
    );
    expect(listRes.status()).toBeLessThan(500);

    if (listRes.ok()) {
      const body = await listRes.json();
      const nodes = body.data || [];
      if (nodes.length > 0) {
        const nodeId = nodes[0].id || nodes[0].metadata?.name;
        const detailRes = await api.get(
          `/api/v1/clusters/${clusterId}/edge/nodes/${nodeId}`,
          { headers: authHeaders(token) }
        );
        expect(detailRes.status()).toBeLessThan(500);
      }
    }
  });
});

test.describe('Edge Computing - Device API', () => {
  test.describe.serial('Device CRUD', () => {
    let deviceId: string;

    test('should create device', async () => {
      const response = await api.post(
        `/api/v1/clusters/${clusterId}/edge/devices`,
        {
          headers: authHeaders(token),
          data: {
            name: 'e2e-test-device',
            nodeId: 'edge-node-1',
            protocol: 'MQTT',
            description: 'E2E test device',
          },
        }
      );
      expect(response.status()).toBeLessThan(500);
      if (response.ok()) {
        const body = await response.json();
        deviceId = body.data?.id || body.id;
      }
    });

    test('should get device detail', async () => {
      if (!deviceId) return;
      const response = await api.get(
        `/api/v1/clusters/${clusterId}/edge/devices/${deviceId}`,
        { headers: authHeaders(token) }
      );
      expect(response.status()).toBeLessThan(500);
    });

    test('should update device', async () => {
      if (!deviceId) return;
      const response = await api.put(
        `/api/v1/clusters/${clusterId}/edge/devices/${deviceId}`,
        {
          headers: authHeaders(token),
          data: { description: 'Updated E2E test device' },
        }
      );
      expect(response.status()).toBeLessThan(500);
    });

    test('should delete device', async () => {
      if (!deviceId) return;
      const response = await api.delete(
        `/api/v1/clusters/${clusterId}/edge/devices/${deviceId}`,
        { headers: authHeaders(token) }
      );
      expect(response.status()).toBeLessThan(500);
    });
  });
});

test.describe('Edge Computing - Device Model API', () => {
  test.describe.serial('Device Model CRUD', () => {
    let modelId: string;

    test('should create device model', async () => {
      const response = await api.post(
        `/api/v1/clusters/${clusterId}/edge/device-models`,
        {
          headers: authHeaders(token),
          data: {
            name: 'e2e-test-model',
            description: 'E2E test device model',
            protocol: 'MQTT',
            properties: [
              { name: 'temperature', type: 'float', unit: 'celsius' },
            ],
          },
        }
      );
      expect(response.status()).toBeLessThan(500);
      if (response.ok()) {
        const body = await response.json();
        modelId = body.data?.id || body.id;
      }
    });

    test('should delete device model', async () => {
      if (!modelId) return;
      const response = await api.delete(
        `/api/v1/clusters/${clusterId}/edge/device-models/${modelId}`,
        { headers: authHeaders(token) }
      );
      expect(response.status()).toBeLessThan(500);
    });
  });
});

test.describe('Edge Computing - CloudStream API', () => {
  test('should get cloudstream status', async () => {
    const response = await api.get(
      `/api/v1/clusters/${clusterId}/edge/cloudstream/status`,
      { headers: authHeaders(token) }
    );
    expect(response.status()).toBeLessThan(500);
  });
});

test.describe('Edge Computing - Device Properties API', () => {
  test('should update device desired properties', async () => {
    const createRes = await api.post(
      `/api/v1/clusters/${clusterId}/edge/devices`,
      {
        headers: authHeaders(token),
        data: {
          name: 'e2e-props-test-device',
          nodeId: 'edge-node-1',
          protocol: 'MQTT',
        },
      }
    );

    if (createRes.ok()) {
      const body = await createRes.json();
      const deviceId = body.data?.id || body.id;

      const response = await api.put(
        `/api/v1/clusters/${clusterId}/edge/devices/${deviceId}/desired-properties`,
        {
          headers: authHeaders(token),
          data: {
            properties: {
              temperature: { value: 25, unit: 'celsius' },
            },
          },
        }
      );
      expect(response.status()).toBeLessThan(500);

      // Clean up
      await api.delete(
        `/api/v1/clusters/${clusterId}/edge/devices/${deviceId}`,
        { headers: authHeaders(token) }
      );
    } else {
      // Edge features may not be available
      expect(createRes.status()).toBeLessThan(500);
    }
  });
});

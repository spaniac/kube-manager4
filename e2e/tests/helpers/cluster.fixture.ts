import { createApiContext, authHeaders } from './api.helper';

export async function registerTestCluster() {
  const { api, token } = await createApiContext();
  const kubeconfigPath = process.env.KUBECONFIG || `${process.env.HOME}/.kube/config`;
  const fs = await import('fs');
  const kubeconfig = fs.readFileSync(kubeconfigPath, 'utf-8');

  const response = await api.post('/api/v1/clusters', {
    headers: authHeaders(token),
    data: {
      name: 'e2e-test-cluster',
      description: 'E2E test cluster',
      kubeconfig,
    },
  });
  const body = await response.json();
  return { clusterId: body.data?.id || body.id, api, token };
}

export async function deleteTestCluster(api: any, token: string, clusterId: string) {
  await api.delete(`/api/v1/clusters/${clusterId}`, {
    headers: authHeaders(token),
  });
}

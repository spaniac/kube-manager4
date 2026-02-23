import { createApiContext, authHeaders } from './api.helper';

export async function registerTestCluster() {
  const { api, token } = await createApiContext();
  let kubeconfig: string;
  try {
    const fs = await import('fs');
    const kubeconfigPath = process.env.KUBECONFIG || `${process.env.HOME}/.kube/config`;
    kubeconfig = fs.readFileSync(kubeconfigPath, 'utf-8');
  } catch {
    return { clusterId: '', api, token };
  }

  const response = await api.post('/api/v1/clusters', {
    headers: authHeaders(token),
    data: {
      name: 'e2e-test-cluster',
      description: 'E2E test cluster',
      kubeconfig,
    },
  });

  let clusterId = '';
  if (response.ok()) {
    const body = await response.json();
    clusterId = body.data?.id || body.id || '';
  }
  return { clusterId, api, token };
}

export async function deleteTestCluster(api: any, token: string, clusterId: string) {
  await api.delete(`/api/v1/clusters/${clusterId}`, {
    headers: authHeaders(token),
  });
}

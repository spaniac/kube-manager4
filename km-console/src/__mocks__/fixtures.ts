import type { ApiResponse, PageResponse } from '@/lib/api/types';

let fixtureCounter = 0;
function nextId(): string {
  return `test-uid-${++fixtureCounter}`;
}

export function makeCluster(
  overrides: Partial<{
    id: string;
    name: string;
    displayName: string;
    status: string;
    type: string;
    version: string;
    provider: string;
    region: string;
    nodeCount: number;
  }> = {},
) {
  return {
    id: overrides.id ?? nextId(),
    name: overrides.name ?? 'test-cluster',
    displayName: overrides.displayName ?? 'Test Cluster',
    status: overrides.status ?? 'CONNECTED',
    type: overrides.type ?? 'STANDARD',
    version: overrides.version ?? '1.28.0',
    provider: overrides.provider ?? 'AWS',
    region: overrides.region ?? 'ap-northeast-2',
    nodeCount: overrides.nodeCount ?? 3,
    createdAt: '2024-01-01T00:00:00Z',
    updatedAt: '2024-01-01T00:00:00Z',
  };
}

export function makePod(overrides: Partial<K8sPod> = {}): K8sPod {
  const uid = nextId();
  return {
    apiVersion: 'v1',
    kind: 'Pod',
    metadata: {
      name: 'test-pod',
      namespace: 'default',
      uid,
      resourceVersion: '1',
      creationTimestamp: '2024-01-01T00:00:00Z',
      ...overrides.metadata,
    },
    spec: {
      containers: [
        {
          name: 'app',
          image: 'nginx:latest',
        },
      ],
      ...overrides.spec,
    },
    status: {
      phase: 'Running',
      containerStatuses: [
        {
          name: 'app',
          ready: true,
          restartCount: 0,
          state: { running: { startedAt: '2024-01-01T00:00:00Z' } },
          image: 'nginx:latest',
          imageID: 'docker://sha256:abc',
        },
      ],
      ...overrides.status,
    },
  };
}

export function makeDeployment(overrides: Partial<K8sDeployment> = {}): K8sDeployment {
  const uid = nextId();
  return {
    apiVersion: 'apps/v1',
    kind: 'Deployment',
    metadata: {
      name: 'test-deployment',
      namespace: 'default',
      uid,
      resourceVersion: '1',
      creationTimestamp: '2024-01-01T00:00:00Z',
      ...overrides.metadata,
    },
    spec: {
      replicas: 3,
      selector: { matchLabels: { app: 'test' } },
      template: {
        metadata: { labels: { app: 'test' } },
        spec: {
          containers: [{ name: 'app', image: 'nginx:latest' }],
        },
      },
      ...overrides.spec,
    },
    status: {
      replicas: 3,
      readyReplicas: 3,
      availableReplicas: 3,
      updatedReplicas: 3,
      ...overrides.status,
    },
  };
}

export function makeApiResponse<T>(data: T): ApiResponse<T> {
  return {
    data,
    meta: {
      requestId: nextId(),
      timestamp: new Date().toISOString(),
    },
  };
}

export function makePageResponse<T>(
  items: T[],
  overrides: Partial<PageResponse<T>> = {},
): PageResponse<T> {
  return {
    items,
    page: overrides.page ?? 0,
    size: overrides.size ?? 20,
    totalItems: overrides.totalItems ?? items.length,
    totalPages: overrides.totalPages ?? 1,
    hasNext: overrides.hasNext ?? false,
    hasPrevious: overrides.hasPrevious ?? false,
  };
}

export function resetFixtureCounter(): void {
  fixtureCounter = 0;
}

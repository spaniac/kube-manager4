import { http, HttpResponse } from 'msw';

const API_BASE = '/api/v1';

export const handlers = [
  http.get(`${API_BASE}/clusters`, () => {
    return HttpResponse.json({
      data: {
        items: [
          {
            id: 'cluster-1',
            name: 'dev-cluster',
            displayName: 'Development Cluster',
            status: 'CONNECTED',
            type: 'STANDARD',
            version: '1.28.0',
            provider: 'AWS',
            region: 'ap-northeast-2',
            nodeCount: 3,
            createdAt: '2024-01-01T00:00:00Z',
            updatedAt: '2024-01-01T00:00:00Z',
          },
        ],
        page: 0,
        size: 20,
        totalItems: 1,
        totalPages: 1,
        hasNext: false,
        hasPrevious: false,
      },
      meta: {
        requestId: 'test-request-id',
        timestamp: new Date().toISOString(),
      },
    });
  }),

  http.post(`${API_BASE}/auth/login`, async ({ request }) => {
    const body = (await request.json()) as { username: string; password: string };
    if (body.username === 'admin' && body.password === 'password') {
      return HttpResponse.json({
        data: {
          accessToken: 'test-access-token',
          refreshToken: 'test-refresh-token',
          expiresIn: 3600,
        },
        meta: {
          requestId: 'test-request-id',
          timestamp: new Date().toISOString(),
        },
      });
    }
    return HttpResponse.json(
      {
        data: {
          code: 'AUTH_001',
          message: 'Invalid credentials',
          detail: null,
          timestamp: new Date().toISOString(),
          traceId: 'test-trace-id',
          path: '/api/v1/auth/login',
          validationErrors: null,
        },
      },
      { status: 401 },
    );
  }),

  http.post(`${API_BASE}/auth/token/refresh`, async ({ request }) => {
    const body = (await request.json()) as { refreshToken: string };
    if (body.refreshToken === 'valid-refresh-token') {
      return HttpResponse.json({
        data: {
          accessToken: 'new-access-token',
          refreshToken: 'new-refresh-token',
          expiresIn: 3600,
        },
        meta: {
          requestId: 'test-request-id',
          timestamp: new Date().toISOString(),
        },
      });
    }
    return HttpResponse.json(
      {
        data: {
          code: 'AUTH_002',
          message: 'Invalid refresh token',
          detail: null,
          timestamp: new Date().toISOString(),
          traceId: 'test-trace-id',
          path: '/api/v1/auth/token/refresh',
          validationErrors: null,
        },
      },
      { status: 401 },
    );
  }),
];

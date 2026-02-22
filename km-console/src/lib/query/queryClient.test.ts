import { QueryClient } from '@tanstack/react-query';
import { createQueryClient } from '@/lib/query/queryClient';
import { ApiError } from '@/lib/api/client';

function makeApiError(status: number): ApiError {
  return new ApiError(
    {
      code: 'ERR',
      message: 'error',
      detail: null,
      timestamp: new Date().toISOString(),
      traceId: 'trace-1',
      path: '/api/v1/test',
      validationErrors: null,
    },
    status,
  );
}

describe('createQueryClient', () => {
  let client: QueryClient;

  beforeEach(() => {
    client = createQueryClient();
  });

  it('returns a QueryClient instance', () => {
    expect(client).toBeInstanceOf(QueryClient);
  });

  it('sets staleTime to 30 seconds', () => {
    const options = client.getDefaultOptions();
    expect(options.queries?.staleTime).toBe(30 * 1000);
  });

  it('sets gcTime to 5 minutes', () => {
    const options = client.getDefaultOptions();
    expect(options.queries?.gcTime).toBe(5 * 60 * 1000);
  });

  it('enables refetchOnWindowFocus', () => {
    const options = client.getDefaultOptions();
    expect(options.queries?.refetchOnWindowFocus).toBe(true);
  });

  it('sets mutations retry to false', () => {
    const options = client.getDefaultOptions();
    expect(options.mutations?.retry).toBe(false);
  });

  describe('query retry logic', () => {
    function getRetry() {
      const options = client.getDefaultOptions();
      return options.queries?.retry as (failureCount: number, error: unknown) => boolean;
    }

    it('returns false for ApiError 401', () => {
      const retry = getRetry();
      expect(retry(0, makeApiError(401))).toBe(false);
    });

    it('returns false for ApiError 403', () => {
      const retry = getRetry();
      expect(retry(0, makeApiError(403))).toBe(false);
    });

    it('returns false for ApiError 404', () => {
      const retry = getRetry();
      expect(retry(0, makeApiError(404))).toBe(false);
    });

    it('returns true for ApiError 500 when failureCount < 3', () => {
      const retry = getRetry();
      expect(retry(2, makeApiError(500))).toBe(true);
    });

    it('returns false for ApiError 500 when failureCount >= 3', () => {
      const retry = getRetry();
      expect(retry(3, makeApiError(500))).toBe(false);
    });

    it('retries regular (non-ApiError) errors up to 3 times', () => {
      const retry = getRetry();
      expect(retry(2, new Error('network error'))).toBe(true);
      expect(retry(3, new Error('network error'))).toBe(false);
    });
  });
});

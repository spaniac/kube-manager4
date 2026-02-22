import { ApiError, apiClient } from './client';
import type { ErrorResponse } from './types';

function makeErrorResponse(overrides: Partial<ErrorResponse> = {}): ErrorResponse {
  return {
    code: 'ERR_NOT_FOUND',
    message: 'Resource not found',
    detail: 'The requested resource could not be located.',
    timestamp: '2024-01-01T00:00:00Z',
    traceId: 'trace-abc-123',
    path: '/api/v1/pods',
    validationErrors: null,
    ...overrides,
  };
}

describe('ApiError', () => {
  it('sets message from errorResponse.message', () => {
    const err = new ApiError(makeErrorResponse({ message: 'Not found' }), 404);
    expect(err.message).toBe('Not found');
  });

  it('sets status from the second constructor argument', () => {
    const err = new ApiError(makeErrorResponse(), 404);
    expect(err.status).toBe(404);
  });

  it('sets code from errorResponse.code', () => {
    const err = new ApiError(makeErrorResponse({ code: 'ERR_UNAUTHORIZED' }), 401);
    expect(err.code).toBe('ERR_UNAUTHORIZED');
  });

  it('sets detail from errorResponse.detail', () => {
    const err = new ApiError(makeErrorResponse({ detail: 'Token expired' }), 401);
    expect(err.detail).toBe('Token expired');
  });

  it('sets detail to null when errorResponse.detail is null', () => {
    const err = new ApiError(makeErrorResponse({ detail: null }), 500);
    expect(err.detail).toBeNull();
  });

  it('sets traceId from errorResponse.traceId', () => {
    const err = new ApiError(makeErrorResponse({ traceId: 'trace-xyz-999' }), 500);
    expect(err.traceId).toBe('trace-xyz-999');
  });

  it('sets validationErrors from errorResponse.validationErrors', () => {
    const validationErrors = [{ field: 'name', message: 'Required', rejectedValue: '' }];
    const err = new ApiError(makeErrorResponse({ validationErrors }), 422);
    expect(err.validationErrors).toEqual(validationErrors);
  });

  it('has name equal to "ApiError"', () => {
    const err = new ApiError(makeErrorResponse(), 500);
    expect(err.name).toBe('ApiError');
  });

  it('is an instance of Error', () => {
    const err = new ApiError(makeErrorResponse(), 500);
    expect(err).toBeInstanceOf(Error);
  });
});

describe('apiClient', () => {
  it('is defined', () => {
    expect(apiClient).toBeTruthy();
  });
});

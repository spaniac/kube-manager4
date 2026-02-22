export type ApiResponse<T> = {
  data: T;
  meta: {
    requestId: string;
    timestamp: string;
  };
};

export type PageResponse<T> = {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
};

export type PageParams = {
  page?: number;
  size?: number;
  sort?: string;
  search?: string;
};

export type ErrorResponse = {
  code: string;
  message: string;
  detail: string | null;
  timestamp: string;
  traceId: string;
  path: string;
  validationErrors: ValidationError[] | null;
};

export type ValidationError = {
  field: string;
  message: string;
  rejectedValue: unknown;
};

export function toPageResponse<T>(items: T[]): PageResponse<T> {
  return {
    items,
    page: 1,
    size: items.length,
    totalItems: items.length,
    totalPages: 1,
    hasNext: false,
    hasPrevious: false,
  };
}

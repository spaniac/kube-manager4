export type AuditAction = 'CREATE' | 'UPDATE' | 'DELETE' | 'EXEC' | 'LOGIN' | 'LOGOUT';

export type AuditLog = {
  id: number;
  userId: number;
  username: string;
  clusterId?: number;
  clusterName?: string;
  action: AuditAction;
  resourceType: string;
  resourceName: string;
  namespace?: string;
  responseCode: number;
  ipAddress: string;
  traceId: string;
  requestBody?: string;
  createdAt: string;
};

export type AuditLogSearchParams = {
  page?: number;
  size?: number;
  sort?: string;
  userId?: number;
  username?: string;
  clusterId?: number;
  action?: AuditAction;
  resourceType?: string;
  startTime?: string;
  endTime?: string;
};

export type AuditLogHistogram = {
  buckets: AuditLogHistogramBucket[];
};

export type AuditLogHistogramBucket = {
  timestamp: string;
  count: number;
};

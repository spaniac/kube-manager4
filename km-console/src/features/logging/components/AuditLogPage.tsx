import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Search, Filter } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { queryKeys } from '@/lib/query/queryKeys';
import { loggingApi } from '../api/loggingApi';
import { AuditLogDetailDialog } from './AuditLogDetailDialog';
import type { AuditAction, AuditLog, AuditLogSearchParams } from '../types/logging';

const AUDIT_ACTIONS: AuditAction[] = ['CREATE', 'UPDATE', 'DELETE', 'EXEC', 'LOGIN', 'LOGOUT'];

export function Component() {
  const { t } = useTranslation();
  const [selectedLog, setSelectedLog] = useState<AuditLog | null>(null);
  const [filters, setFilters] = useState<AuditLogSearchParams>({
    page: 1,
    size: 20,
  });
  const [username, setUsername] = useState('');
  const [action, setAction] = useState<string>('');
  const [resourceType, setResourceType] = useState('');
  const [startTime, setStartTime] = useState('');
  const [endTime, setEndTime] = useState('');

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.auditLog.list(filters),
    queryFn: () => loggingApi.searchAuditLogs(filters),
  });

  const handleSearch = () => {
    const newFilters: AuditLogSearchParams = {
      page: 1,
      size: 20,
    };
    if (username) newFilters.username = username;
    if (action) newFilters.action = action as AuditAction;
    if (resourceType) newFilters.resourceType = resourceType;
    if (startTime) newFilters.startTime = new Date(startTime).toISOString();
    if (endTime) newFilters.endTime = new Date(endTime).toISOString();
    setFilters(newFilters);
  };

  const handlePageChange = (page: number) => {
    setFilters((prev) => ({ ...prev, page }));
  };

  if (isLoading) return <LoadingSkeleton type="table" />;

  const logs = data?.items ?? [];

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">{t('auditLog.title')}</h1>

      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Filter className="h-4 w-4" />
            {t('auditLog.filters')}
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
            <div className="space-y-1">
              <label className="text-sm font-medium">{t('auditLog.username')}</label>
              <Input
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder={t('auditLog.usernamePlaceholder')}
              />
            </div>
            <div className="space-y-1">
              <label className="text-sm font-medium">{t('auditLog.action')}</label>
              <Select value={action} onValueChange={setAction}>
                <SelectTrigger>
                  <SelectValue placeholder={t('auditLog.allActions')} />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value=" ">{t('auditLog.allActions')}</SelectItem>
                  {AUDIT_ACTIONS.map((a) => (
                    <SelectItem key={a} value={a}>
                      {a}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-1">
              <label className="text-sm font-medium">{t('auditLog.resourceType')}</label>
              <Input
                value={resourceType}
                onChange={(e) => setResourceType(e.target.value)}
                placeholder="Deployment, Pod, ..."
              />
            </div>
            <div className="space-y-1">
              <label className="text-sm font-medium">{t('auditLog.startTime')}</label>
              <Input
                type="datetime-local"
                value={startTime}
                onChange={(e) => setStartTime(e.target.value)}
              />
            </div>
            <div className="space-y-1">
              <label className="text-sm font-medium">{t('auditLog.endTime')}</label>
              <Input
                type="datetime-local"
                value={endTime}
                onChange={(e) => setEndTime(e.target.value)}
              />
            </div>
            <div className="flex items-end">
              <Button onClick={handleSearch} className="w-full">
                <Search className="mr-2 h-4 w-4" />
                {t('common.search')}
              </Button>
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>
            {t('auditLog.results')}
            {data && (
              <span className="ml-2 text-sm font-normal text-[hsl(var(--muted-foreground))]">
                ({data.totalItems} {t('auditLog.total')})
              </span>
            )}
          </CardTitle>
        </CardHeader>
        <CardContent>
          {logs.length === 0 ? (
            <EmptyState title={t('auditLog.empty')} description={t('auditLog.emptyDescription')} />
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>{t('auditLog.time')}</TableHead>
                    <TableHead>{t('auditLog.username')}</TableHead>
                    <TableHead>{t('auditLog.action')}</TableHead>
                    <TableHead>{t('auditLog.resourceType')}</TableHead>
                    <TableHead>{t('auditLog.resourceName')}</TableHead>
                    <TableHead>{t('auditLog.cluster')}</TableHead>
                    <TableHead>{t('auditLog.responseCode')}</TableHead>
                    <TableHead>{t('auditLog.ipAddress')}</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {logs.map((log) => (
                    <TableRow
                      key={log.id}
                      className="cursor-pointer hover:bg-[hsl(var(--accent))]"
                      onClick={() => setSelectedLog(log)}
                    >
                      <TableCell className="whitespace-nowrap text-sm">
                        {new Date(log.createdAt).toLocaleString()}
                      </TableCell>
                      <TableCell className="font-medium">{log.username}</TableCell>
                      <TableCell>
                        <ActionBadge action={log.action} />
                      </TableCell>
                      <TableCell>{log.resourceType}</TableCell>
                      <TableCell className="font-mono text-sm">{log.resourceName}</TableCell>
                      <TableCell>{log.clusterName ?? '-'}</TableCell>
                      <TableCell>
                        <Badge variant={log.responseCode < 400 ? 'default' : 'destructive'}>
                          {log.responseCode}
                        </Badge>
                      </TableCell>
                      <TableCell className="font-mono text-xs">{log.ipAddress}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>

              {data && data.totalPages > 1 && (
                <div className="mt-4 flex items-center justify-center gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={!data.hasPrevious}
                    onClick={() => handlePageChange((filters.page ?? 1) - 1)}
                  >
                    {t('common.previous')}
                  </Button>
                  <span className="text-sm text-[hsl(var(--muted-foreground))]">
                    {filters.page ?? 1} / {data.totalPages}
                  </span>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={!data.hasNext}
                    onClick={() => handlePageChange((filters.page ?? 1) + 1)}
                  >
                    {t('common.next')}
                  </Button>
                </div>
              )}
            </>
          )}
        </CardContent>
      </Card>

      <AuditLogDetailDialog
        log={selectedLog}
        open={!!selectedLog}
        onOpenChange={(open) => !open && setSelectedLog(null)}
      />
    </div>
  );
}

Component.displayName = 'AuditLogPage';

function ActionBadge({ action }: { action: AuditAction }) {
  const variantMap: Record<AuditAction, 'destructive' | 'default' | 'secondary'> = {
    CREATE: 'default',
    UPDATE: 'default',
    DELETE: 'destructive',
    EXEC: 'secondary',
    LOGIN: 'secondary',
    LOGOUT: 'secondary',
  };
  return <Badge variant={variantMap[action]}>{action}</Badge>;
}

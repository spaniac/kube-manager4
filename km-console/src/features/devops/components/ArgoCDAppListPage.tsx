import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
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
import { formatAge } from '@/lib/utils/format';
import { devopsApi } from '../api/devopsApi';
import { ArgoCDAppSyncButton } from './ArgoCDAppSyncButton';
import type { ArgoCDApplication } from '../types/devops';

function SyncStatusBadge({ status }: { status: ArgoCDApplication['syncStatus'] }) {
  const variantMap: Record<string, 'default' | 'secondary' | 'destructive' | 'outline'> = {
    Synced: 'secondary',
    OutOfSync: 'default',
    Unknown: 'outline',
  };
  return <Badge variant={variantMap[status] ?? 'outline'}>{status}</Badge>;
}

function HealthStatusBadge({ status }: { status: ArgoCDApplication['healthStatus'] }) {
  const variantMap: Record<string, 'default' | 'secondary' | 'destructive' | 'outline'> = {
    Healthy: 'secondary',
    Degraded: 'destructive',
    Progressing: 'default',
    Suspended: 'outline',
    Missing: 'destructive',
    Unknown: 'outline',
  };
  return <Badge variant={variantMap[status] ?? 'outline'}>{status}</Badge>;
}

export function Component() {
  const { t } = useTranslation();

  const { data, isLoading } = useQuery({
    queryKey: ['devops', 'argocd'],
    queryFn: () => devopsApi.listArgoCDApplications(),
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const apps = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('devops.argocd.title')}</h1>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('devops.argocd.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {apps.length === 0 ? (
            <EmptyState
              title={t('devops.argocd.empty')}
              description={t('devops.argocd.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('devops.argocd.project')}</TableHead>
                  <TableHead>{t('devops.argocd.syncStatus')}</TableHead>
                  <TableHead>{t('devops.argocd.healthStatus')}</TableHead>
                  <TableHead>{t('devops.argocd.repo')}</TableHead>
                  <TableHead>{t('devops.argocd.lastSynced')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {apps.map((app) => (
                  <TableRow key={app.name}>
                    <TableCell className="font-medium">{app.name}</TableCell>
                    <TableCell>{app.argocdName}</TableCell>
                    <TableCell>
                      <SyncStatusBadge status={app.syncStatus} />
                    </TableCell>
                    <TableCell>
                      <HealthStatusBadge status={app.healthStatus} />
                    </TableCell>
                    <TableCell className="max-w-xs truncate font-mono text-xs">
                      {app.gitRepoUrl}
                    </TableCell>
                    <TableCell>{app.lastSyncedAt ? formatAge(app.lastSyncedAt) : '-'}</TableCell>
                    <TableCell className="text-right">
                      <ArgoCDAppSyncButton appName={app.name} />
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>
    </div>
  );
}

Component.displayName = 'ArgoCDAppListPage';

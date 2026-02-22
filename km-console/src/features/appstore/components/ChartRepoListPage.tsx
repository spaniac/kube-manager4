import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { Plus, Trash2, RefreshCw } from 'lucide-react';
import { Button } from '@/components/ui/button';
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
import { ConfirmDialog } from '@/components/shared/ConfirmDialog';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { formatAge } from '@/lib/utils/format';
import { appstoreApi } from '../api/appstoreApi';
import { ChartRepoCreateDialog } from './ChartRepoCreateDialog';
import type { ChartRepository, SyncStatus } from '../types/appstore';

function SyncStatusBadge({ status }: { status: SyncStatus }) {
  const variantMap: Record<SyncStatus, 'default' | 'secondary' | 'destructive' | 'outline'> = {
    SYNCED: 'secondary',
    SYNCING: 'default',
    FAILED: 'destructive',
    PENDING: 'outline',
  };
  return <Badge variant={variantMap[status]}>{status}</Badge>;
}

export function Component() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<ChartRepository | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['appstore', 'repositories'],
    queryFn: () => appstoreApi.listRepositories(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => appstoreApi.deleteRepository(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appstore', 'repositories'] });
      setDeleteTarget(null);
    },
  });

  const syncMutation = useMutation({
    mutationFn: (id: string) => appstoreApi.syncRepository(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appstore', 'repositories'] });
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const repos = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('appstore.repos.title')}</h1>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('appstore.repos.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('appstore.repos.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {repos.length === 0 ? (
            <EmptyState
              title={t('appstore.repos.empty')}
              description={t('appstore.repos.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('appstore.repos.url')}</TableHead>
                  <TableHead>{t('appstore.repos.type')}</TableHead>
                  <TableHead>{t('appstore.repos.syncStatus')}</TableHead>
                  <TableHead>{t('appstore.repos.lastSynced')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {repos.map((repo) => (
                  <TableRow key={repo.id}>
                    <TableCell className="font-medium">{repo.name}</TableCell>
                    <TableCell className="max-w-xs truncate font-mono text-xs">
                      {repo.url}
                    </TableCell>
                    <TableCell>
                      <Badge variant="secondary">{repo.repoType}</Badge>
                    </TableCell>
                    <TableCell>
                      <SyncStatusBadge status={repo.syncStatus} />
                    </TableCell>
                    <TableCell>{repo.lastSyncedAt ? formatAge(repo.lastSyncedAt) : '-'}</TableCell>
                    <TableCell className="text-right">
                      <div className="flex justify-end gap-1">
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => syncMutation.mutate(String(repo.id))}
                          disabled={syncMutation.isPending}
                        >
                          <RefreshCw
                            className={`h-4 w-4 ${syncMutation.isPending ? 'animate-spin' : ''}`}
                          />
                        </Button>
                        <Button variant="ghost" size="icon" onClick={() => setDeleteTarget(repo)}>
                          <Trash2 className="h-4 w-4 text-destructive" />
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      <ChartRepoCreateDialog open={showCreateDialog} onOpenChange={setShowCreateDialog} />

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('appstore.repos.deleteTitle')}
        description={t('appstore.repos.deleteDescription', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'ChartRepoListPage';

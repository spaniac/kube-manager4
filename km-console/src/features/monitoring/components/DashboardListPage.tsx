import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { Plus, Trash2, Pencil } from 'lucide-react';
import { Button } from '@/components/ui/button';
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
import { queryKeys } from '@/lib/query/queryKeys';
import { monitoringApi } from '../api/monitoringApi';
import type { Dashboard } from '../types/monitoring';

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [deleteTarget, setDeleteTarget] = useState<Dashboard | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.monitoring.dashboards(),
    queryFn: () => monitoringApi.listDashboards(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => monitoringApi.deleteDashboard(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.monitoring.dashboards() });
      setDeleteTarget(null);
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const dashboards = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('monitoring.dashboards.title')}</h1>
        <Button onClick={() => navigate('/monitoring/dashboards/create')}>
          <Plus className="mr-2 h-4 w-4" />
          {t('monitoring.dashboards.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('monitoring.dashboards.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {dashboards.length === 0 ? (
            <EmptyState
              title={t('monitoring.dashboards.empty')}
              description={t('monitoring.dashboards.emptyDescription')}
              action={
                <Button onClick={() => navigate('/monitoring/dashboards/create')}>
                  <Plus className="mr-2 h-4 w-4" />
                  {t('monitoring.dashboards.create')}
                </Button>
              }
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('monitoring.dashboards.description')}</TableHead>
                  <TableHead>{t('monitoring.dashboards.panels')}</TableHead>
                  <TableHead>{t('common.createdAt')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {dashboards.map((dashboard) => (
                  <TableRow
                    key={dashboard.id}
                    className="cursor-pointer hover:bg-[hsl(var(--accent))]"
                  >
                    <TableCell className="font-medium">{dashboard.name}</TableCell>
                    <TableCell>{dashboard.description ?? '-'}</TableCell>
                    <TableCell>{dashboard.panels.length}</TableCell>
                    <TableCell>{new Date(dashboard.createdAt).toLocaleDateString()}</TableCell>
                    <TableCell className="text-right">
                      <div className="flex justify-end gap-2">
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => navigate(`/monitoring/dashboards/${dashboard.id}/edit`)}
                        >
                          <Pencil className="h-4 w-4" />
                        </Button>
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => setDeleteTarget(dashboard)}
                        >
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

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('monitoring.dashboards.deleteTitle')}
        description={t('monitoring.dashboards.deleteDescription', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'DashboardListPage';

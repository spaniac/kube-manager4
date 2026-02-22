import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Plus, Trash2, Settings } from 'lucide-react';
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
import { queryKeys } from '@/lib/query/queryKeys';
import { workspaceApi } from '../api/workspaceApi';
import type { WorkspaceInfo } from '../types/workspace';

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [deleteTarget, setDeleteTarget] = useState<WorkspaceInfo | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.workspaces.list(),
    queryFn: () => workspaceApi.list(),
  });

  const deleteMutation = useMutation({
    mutationFn: (workspaceId: string) => workspaceApi.delete(workspaceId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.workspaces.all });
      setDeleteTarget(null);
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const workspaces = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('nav.workspaces')}</h1>
        <Button onClick={() => navigate('/workspaces/create')}>
          <Plus className="mr-2 h-4 w-4" />
          {t('workspace.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('workspace.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {workspaces.length === 0 ? (
            <EmptyState
              title={t('workspace.empty.title')}
              description={t('workspace.empty.description')}
              action={
                <Button onClick={() => navigate('/workspaces/create')}>
                  <Plus className="mr-2 h-4 w-4" />
                  {t('workspace.create')}
                </Button>
              }
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('workspace.name')}</TableHead>
                  <TableHead>{t('workspace.displayName')}</TableHead>
                  <TableHead>{t('workspace.status')}</TableHead>
                  <TableHead>{t('workspace.createdAt')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {workspaces.map((ws) => (
                  <TableRow
                    key={ws.id}
                    className="cursor-pointer hover:bg-[hsl(var(--accent))]"
                    onClick={() => navigate(`/workspaces/${ws.id}`)}
                  >
                    <TableCell className="font-medium">{ws.name}</TableCell>
                    <TableCell>{ws.displayName ?? '-'}</TableCell>
                    <TableCell>
                      <WorkspaceStatusBadge status={ws.status} />
                    </TableCell>
                    <TableCell>{new Date(ws.createdAt).toLocaleDateString()}</TableCell>
                    <TableCell className="text-right">
                      <div className="flex justify-end gap-2" onClick={(e) => e.stopPropagation()}>
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => navigate(`/workspaces/${ws.id}`)}
                        >
                          <Settings className="h-4 w-4" />
                        </Button>
                        <Button variant="ghost" size="icon" onClick={() => setDeleteTarget(ws)}>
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
        title={t('workspace.delete.title')}
        description={t('workspace.delete.description', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        onCancel={() => setDeleteTarget(null)}
        loading={deleteMutation.isPending}
      />
    </div>
  );
}

Component.displayName = 'WorkspaceListPage';

function WorkspaceStatusBadge({ status }: { status: WorkspaceInfo['status'] }) {
  const variantMap: Record<WorkspaceInfo['status'], 'default' | 'secondary' | 'destructive'> = {
    ACTIVE: 'default',
    SUSPENDED: 'secondary',
    DELETED: 'destructive',
  };
  return <Badge variant={variantMap[status]}>{status}</Badge>;
}

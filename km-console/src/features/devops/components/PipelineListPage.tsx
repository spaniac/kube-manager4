import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Plus, Trash2 } from 'lucide-react';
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
import { devopsApi } from '../api/devopsApi';
import { PipelineCreateDialog } from './PipelineCreateDialog';
import type { Pipeline, PipelineStatus } from '../types/devops';

function PipelineStatusBadge({ status }: { status?: PipelineStatus }) {
  if (!status) return <Badge variant="outline">-</Badge>;
  const variantMap: Record<PipelineStatus, 'default' | 'secondary' | 'destructive' | 'outline'> = {
    PENDING: 'outline',
    RUNNING: 'default',
    SUCCESS: 'secondary',
    FAILED: 'destructive',
    CANCELLED: 'outline',
  };
  return <Badge variant={variantMap[status]}>{status}</Badge>;
}

function PipelineTypeBadge({ type }: { type: string }) {
  return <Badge variant="secondary">{type}</Badge>;
}

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<Pipeline | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['devops', 'pipelines'],
    queryFn: () => devopsApi.listPipelines(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => devopsApi.deletePipeline(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['devops', 'pipelines'] });
      setDeleteTarget(null);
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const pipelines = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('devops.pipelines.title')}</h1>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('devops.pipelines.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('devops.pipelines.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {pipelines.length === 0 ? (
            <EmptyState
              title={t('devops.pipelines.empty')}
              description={t('devops.pipelines.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('devops.pipelines.type')}</TableHead>
                  <TableHead>{t('devops.pipelines.lastStatus')}</TableHead>
                  <TableHead>{t('devops.pipelines.lastRun')}</TableHead>
                  <TableHead>{t('devops.pipelines.cluster')}</TableHead>
                  <TableHead>{t('common.namespace')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {pipelines.map((pipeline) => (
                  <TableRow
                    key={pipeline.id}
                    className="cursor-pointer"
                    onClick={() => navigate(`/devops/pipelines/${pipeline.id}`)}
                  >
                    <TableCell className="font-medium">{pipeline.name}</TableCell>
                    <TableCell>
                      <PipelineTypeBadge type={pipeline.pipelineType} />
                    </TableCell>
                    <TableCell>
                      <PipelineStatusBadge status={pipeline.lastRunStatus as PipelineStatus | undefined} />
                    </TableCell>
                    <TableCell>
                      {pipeline.lastRunAt ? formatAge(pipeline.lastRunAt) : '-'}
                    </TableCell>
                    <TableCell>{String(pipeline.clusterId)}</TableCell>
                    <TableCell>{pipeline.namespace}</TableCell>
                    <TableCell className="text-right">
                      <Button
                        variant="ghost"
                        size="icon"
                        onClick={(e) => {
                          e.stopPropagation();
                          setDeleteTarget(pipeline);
                        }}
                      >
                        <Trash2 className="h-4 w-4 text-destructive" />
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      <PipelineCreateDialog open={showCreateDialog} onOpenChange={setShowCreateDialog} />

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('devops.pipelines.deleteTitle')}
        description={t('devops.pipelines.deleteDescription', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'PipelineListPage';

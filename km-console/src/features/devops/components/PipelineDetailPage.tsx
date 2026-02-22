import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, Play } from 'lucide-react';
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
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { formatAge } from '@/lib/utils/format';
import { devopsApi } from '../api/devopsApi';
import { PipelineRunLogViewer } from './PipelineRunLogViewer';
import type { PipelineStatus, PipelineRun } from '../types/devops';
import { useState } from 'react';

function StatusBadge({ status }: { status?: PipelineStatus }) {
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

export function Component() {
  const { t } = useTranslation();
  const { pipelineId } = useParams<{ pipelineId: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [selectedRun, setSelectedRun] = useState<PipelineRun | null>(null);

  const { data: pipeline, isLoading } = useQuery({
    queryKey: ['devops', 'pipelines', pipelineId],
    queryFn: () => devopsApi.getPipeline(pipelineId!),
    enabled: !!pipelineId,
  });

  const { data: runsData, isLoading: runsLoading } = useQuery({
    queryKey: ['devops', 'pipelines', pipelineId, 'runs'],
    queryFn: () => devopsApi.listPipelineRuns(pipelineId!),
    enabled: !!pipelineId,
  });

  const runMutation = useMutation({
    mutationFn: () => devopsApi.runPipeline(pipelineId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['devops', 'pipelines', pipelineId] });
    },
  });

  if (isLoading) return <LoadingSkeleton type="detail" />;
  if (!pipeline) return null;

  const runs = runsData?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={() => navigate('/devops/pipelines')}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <div className="flex-1">
          <h1 className="text-2xl font-bold">{pipeline.name}</h1>
          <p className="text-sm text-[hsl(var(--muted-foreground))]">{pipeline.description}</p>
        </div>
        <Button onClick={() => runMutation.mutate()} disabled={runMutation.isPending}>
          <Play className="mr-2 h-4 w-4" />
          {t('devops.pipelines.run')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('devops.pipelines.info')}</CardTitle>
        </CardHeader>
        <CardContent>
          <dl className="grid grid-cols-2 gap-4 text-sm md:grid-cols-4">
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('devops.pipelines.type')}</dt>
              <dd>
                <Badge variant="secondary">{pipeline.pipelineType}</Badge>
              </dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('devops.pipelines.trigger')}
              </dt>
              <dd>{pipeline.triggerType}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('devops.pipelines.cluster')}
              </dt>
              <dd>{String(pipeline.clusterId)}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('common.namespace')}</dt>
              <dd>{pipeline.namespace}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('devops.pipelines.branch')}
              </dt>
              <dd>{pipeline.gitBranch}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('devops.pipelines.lastStatus')}
              </dt>
              <dd>
                <StatusBadge status={pipeline.lastRunStatus as PipelineStatus | undefined} />
              </dd>
            </div>
          </dl>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>{t('devops.pipelines.runHistory')}</CardTitle>
        </CardHeader>
        <CardContent>
          {runsLoading ? (
            <LoadingSkeleton type="table" count={3} />
          ) : runs.length === 0 ? (
            <EmptyState
              title={t('devops.pipelines.noRuns')}
              description={t('devops.pipelines.noRunsDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>#</TableHead>
                  <TableHead>{t('common.status')}</TableHead>
                  <TableHead>{t('devops.pipelines.triggeredBy')}</TableHead>
                  <TableHead>{t('devops.pipelines.runName')}</TableHead>
                  <TableHead>{t('devops.pipelines.duration')}</TableHead>
                  <TableHead>{t('devops.pipelines.startedAt')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {runs.map((run) => (
                  <TableRow
                    key={run.id}
                    className="cursor-pointer"
                    onClick={() => setSelectedRun(run)}
                  >
                    <TableCell className="font-mono text-xs">#{run.id}</TableCell>
                    <TableCell>
                      <StatusBadge status={run.status} />
                    </TableCell>
                    <TableCell>{run.triggerType}</TableCell>
                    <TableCell>{run.runName}</TableCell>
                    <TableCell>{run.durationSeconds ? `${run.durationSeconds}s` : '-'}</TableCell>
                    <TableCell>{formatAge(run.startedAt)}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      {selectedRun && <PipelineRunLogViewer run={selectedRun} />}
    </div>
  );
}

Component.displayName = 'PipelineDetailPage';

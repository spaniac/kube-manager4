import { useTranslation } from 'react-i18next';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { formatAge } from '@/lib/utils/format';
import type { PipelineRun, PipelineStatus } from '../types/devops';

type PipelineRunLogViewerProps = {
  run: PipelineRun;
};

function StatusBadge({ status }: { status: PipelineStatus }) {
  const variantMap: Record<PipelineStatus, 'default' | 'secondary' | 'destructive' | 'outline'> = {
    PENDING: 'outline',
    RUNNING: 'default',
    SUCCESS: 'secondary',
    FAILED: 'destructive',
    CANCELLED: 'outline',
  };
  return <Badge variant={variantMap[status]}>{status}</Badge>;
}

export function PipelineRunLogViewer({ run }: PipelineRunLogViewerProps) {
  const { t } = useTranslation();

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <CardTitle className="text-base">{t('devops.pipelines.runDetail')}</CardTitle>
          <StatusBadge status={run.status} />
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <dl className="grid grid-cols-2 gap-3 text-sm md:grid-cols-4">
          <div>
            <dt className="text-[hsl(var(--muted-foreground))]">{t('devops.pipelines.runName')}</dt>
            <dd className="font-medium">{run.runName}</dd>
          </div>
          <div>
            <dt className="text-[hsl(var(--muted-foreground))]">{t('devops.pipelines.trigger')}</dt>
            <dd>{run.triggerType}</dd>
          </div>
          <div>
            <dt className="text-[hsl(var(--muted-foreground))]">{t('devops.pipelines.duration')}</dt>
            <dd>{run.durationSeconds != null ? `${run.durationSeconds}s` : '-'}</dd>
          </div>
          <div>
            <dt className="text-[hsl(var(--muted-foreground))]">{t('devops.pipelines.startedAt')}</dt>
            <dd>{formatAge(run.startedAt)}</dd>
          </div>
          {run.completedAt && (
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('devops.pipelines.completedAt')}</dt>
              <dd>{formatAge(run.completedAt)}</dd>
            </div>
          )}
        </dl>
        <div className="rounded-md bg-[hsl(var(--muted))] p-4">
          <pre className="text-xs font-mono whitespace-pre-wrap text-[hsl(var(--muted-foreground))]">
            {t('devops.pipelines.logPlaceholder')}
          </pre>
        </div>
      </CardContent>
    </Card>
  );
}

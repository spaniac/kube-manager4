import { useTranslation } from 'react-i18next';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { formatPercentage } from '@/lib/utils/format';
import type { ClusterOverview } from '../types/monitoring';

type ClusterOverviewPanelProps = {
  overview: ClusterOverview;
};

export function ClusterOverviewPanel({ overview }: ClusterOverviewPanelProps) {
  const { t } = useTranslation();
  const { metrics } = overview;

  return (
    <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-4">
      <GaugeCard
        title="CPU"
        value={metrics.cpuUsagePercent}
        color={getGaugeColor(metrics.cpuUsagePercent)}
      />
      <GaugeCard
        title={t('monitoring.memory')}
        value={metrics.memoryUsagePercent}
        color={getGaugeColor(metrics.memoryUsagePercent)}
      />
      <StatCard title={t('monitoring.pods')} value={metrics.podCount}>
        <div className="mt-2 flex flex-wrap gap-1">
          {Object.entries(metrics.podStatusDistribution).map(([status, count]) => (
            <Badge
              key={status}
              variant={
                status === 'Running' ? 'default' : status === 'Failed' ? 'destructive' : 'secondary'
              }
              className="text-xs"
            >
              {status}: {count}
            </Badge>
          ))}
        </div>
      </StatCard>
      <StatCard title={t('monitoring.nodes')} value={metrics.nodeCount} />
    </div>
  );
}

function GaugeCard({ title, value, color }: { title: string; value: number; color: string }) {
  return (
    <Card>
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-[hsl(var(--muted-foreground))]">
          {title}
        </CardTitle>
      </CardHeader>
      <CardContent>
        <div className="flex items-end gap-2">
          <span className="text-3xl font-bold">{formatPercentage(value)}</span>
        </div>
        <div className="mt-3 h-2 w-full rounded-full bg-[hsl(var(--muted))]">
          <div
            className="h-2 rounded-full transition-all"
            style={{ width: `${Math.min(value, 100)}%`, backgroundColor: color }}
          />
        </div>
      </CardContent>
    </Card>
  );
}

function StatCard({
  title,
  value,
  children,
}: {
  title: string;
  value: number;
  children?: React.ReactNode;
}) {
  return (
    <Card>
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-[hsl(var(--muted-foreground))]">
          {title}
        </CardTitle>
      </CardHeader>
      <CardContent>
        <span className="text-3xl font-bold">{value}</span>
        {children}
      </CardContent>
    </Card>
  );
}

function getGaugeColor(value: number): string {
  if (value >= 90) return 'hsl(0, 84%, 60%)';
  if (value >= 70) return 'hsl(38, 92%, 50%)';
  return 'hsl(142, 71%, 45%)';
}

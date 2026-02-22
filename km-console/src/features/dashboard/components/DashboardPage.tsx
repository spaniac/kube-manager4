import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Server, Cpu, HardDrive, Box } from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { queryKeys } from '@/lib/query/queryKeys';
import { formatPercentage } from '@/lib/utils/format';
import { dashboardApi } from '../api/dashboardApi';

export function Component() {
  const { t } = useTranslation();
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.dashboard.summary(),
    queryFn: dashboardApi.getSummary,
  });

  if (isLoading) return <LoadingSkeleton type="card-grid" count={4} />;

  const summary = data;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">{t('dashboard.title')}</h1>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-4">
        <SummaryCard
          title={t('dashboard.totalClusters')}
          value={String(summary?.totalClusters ?? 0)}
          subtitle={`${summary?.connectedClusters ?? 0} ${t('dashboard.connected')}`}
          icon={<Server className="h-4 w-4 text-[hsl(var(--muted-foreground))]" />}
        />
        <SummaryCard
          title={t('dashboard.totalNodes')}
          value={String(summary?.totalNodes ?? 0)}
          icon={<HardDrive className="h-4 w-4 text-[hsl(var(--muted-foreground))]" />}
        />
        <SummaryCard
          title={t('dashboard.totalPods')}
          value={String(summary?.totalPods ?? 0)}
          subtitle={`${summary?.runningPods ?? 0} ${t('dashboard.running')}`}
          icon={<Box className="h-4 w-4 text-[hsl(var(--muted-foreground))]" />}
        />
        <SummaryCard
          title={t('dashboard.cpuUsage')}
          value={formatPercentage(summary?.cpuUsagePercent ?? 0)}
          subtitle={`${t('dashboard.memoryUsage')}: ${formatPercentage(summary?.memoryUsagePercent ?? 0)}`}
          icon={<Cpu className="h-4 w-4 text-[hsl(var(--muted-foreground))]" />}
        />
      </div>
    </div>
  );
}

Component.displayName = 'DashboardPage';

type SummaryCardProps = {
  title: string;
  value: string;
  subtitle?: string;
  icon: React.ReactNode;
};

function SummaryCard({ title, value, subtitle, icon }: SummaryCardProps) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        {icon}
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {subtitle && <p className="text-xs text-[hsl(var(--muted-foreground))]">{subtitle}</p>}
      </CardContent>
    </Card>
  );
}

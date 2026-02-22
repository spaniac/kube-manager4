import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Activity } from 'lucide-react';
import { useState } from 'react';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { queryKeys } from '@/lib/query/queryKeys';
import { monitoringApi } from '../api/monitoringApi';
import { ClusterOverviewPanel } from './ClusterOverviewPanel';
import { MetricChart } from './MetricChart';
import { useClusterStore } from '@/stores/clusterStore';

export function Component() {
  const { t } = useTranslation();
  const currentClusterId = useClusterStore((s) => s.currentClusterId);
  const [clusterId, setClusterId] = useState<string>(currentClusterId ?? '');

  const { data: overview, isLoading } = useQuery({
    queryKey: queryKeys.monitoring.overview(clusterId),
    queryFn: () => monitoringApi.getClusterOverview(clusterId),
    enabled: !!clusterId,
    refetchInterval: 30_000,
  });

  const now = new Date();
  const oneHourAgo = new Date(now.getTime() - 3600_000);

  const { data: cpuMetrics } = useQuery({
    queryKey: queryKeys.monitoring.query(clusterId, 'cpu', oneHourAgo.toISOString()),
    queryFn: () =>
      monitoringApi.queryRange({
        clusterId,
        query: 'avg(rate(node_cpu_seconds_total{mode!="idle"}[5m])) by (instance) * 100',
        start: oneHourAgo.toISOString(),
        end: now.toISOString(),
        step: '1m',
      }),
    enabled: !!clusterId,
    refetchInterval: 60_000,
  });

  const { data: memoryMetrics } = useQuery({
    queryKey: queryKeys.monitoring.query(clusterId, 'memory', oneHourAgo.toISOString()),
    queryFn: () =>
      monitoringApi.queryRange({
        clusterId,
        query: '(1 - node_memory_MemAvailable_bytes / node_memory_MemTotal_bytes) * 100',
        start: oneHourAgo.toISOString(),
        end: now.toISOString(),
        step: '1m',
      }),
    enabled: !!clusterId,
    refetchInterval: 60_000,
  });

  if (!clusterId) {
    return (
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold">{t('monitoring.title')}</h1>
          <ClusterSelector value={clusterId} onChange={setClusterId} />
        </div>
        <EmptyState
          title={t('monitoring.selectCluster')}
          description={t('monitoring.selectClusterDescription')}
          icon={<Activity className="h-12 w-12" />}
        />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('monitoring.title')}</h1>
        <ClusterSelector value={clusterId} onChange={setClusterId} />
      </div>

      {isLoading ? (
        <LoadingSkeleton type="card-grid" count={4} />
      ) : overview ? (
        <ClusterOverviewPanel overview={overview} />
      ) : null}

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        {cpuMetrics && (
          <MetricChart title={t('monitoring.cpuUsage')} data={cpuMetrics.result} chartType="area" />
        )}
        {memoryMetrics && (
          <MetricChart
            title={t('monitoring.memoryUsage')}
            data={memoryMetrics.result}
            chartType="area"
          />
        )}
      </div>
    </div>
  );
}

Component.displayName = 'MonitoringDashboardPage';

function ClusterSelector({ value, onChange }: { value: string; onChange: (v: string) => void }) {
  const { t } = useTranslation();

  const { data } = useQuery({
    queryKey: queryKeys.clusters.lists(),
    queryFn: async () => {
      const { apiClient } = await import('@/lib/api/client');
      const response = await apiClient
        .get('clusters')
        .json<{ data: { items: Array<{ id: number; name: string }> } }>();
      return response.data.items;
    },
  });

  return (
    <Select value={value} onValueChange={onChange}>
      <SelectTrigger className="w-[200px]">
        <SelectValue placeholder={t('monitoring.selectCluster')} />
      </SelectTrigger>
      <SelectContent>
        {(data ?? []).map((cluster) => (
          <SelectItem key={cluster.id} value={String(cluster.id)}>
            {cluster.name}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  );
}

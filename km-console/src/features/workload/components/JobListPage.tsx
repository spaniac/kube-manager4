import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { JobList } from './JobList';
import { workloadApi } from '../api/workloadApi';

export function Component() {
  const { t } = useTranslation();
  const clusterId = useClusterStore((s) => s.currentClusterId);
  const namespace = useClusterStore((s) => s.currentNamespace);
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.resources.list(clusterId ?? '', 'jobs', namespace),
    queryFn: () => workloadApi.listJobs(clusterId!, namespace),
    enabled: !!clusterId,
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('workload.job.title')}</h1>
      {data?.items.length ? (
        <JobList jobs={data.items} />
      ) : (
        <EmptyState title={t('common.noData')} />
      )}
    </div>
  );
}
Component.displayName = 'JobListPage';

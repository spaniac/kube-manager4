import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { StatefulSetList } from './StatefulSetList';
import { workloadApi } from '../api/workloadApi';

export function Component() {
  const { t } = useTranslation();
  const clusterId = useClusterStore((s) => s.currentClusterId);
  const namespace = useClusterStore((s) => s.currentNamespace);
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.resources.list(clusterId ?? '', 'statefulsets', namespace),
    queryFn: () => workloadApi.listStatefulSets(clusterId!, namespace),
    enabled: !!clusterId,
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('workload.statefulset.title')}</h1>
      {data?.items.length ? (
        <StatefulSetList statefulSets={data.items} />
      ) : (
        <EmptyState title={t('common.noData')} />
      )}
    </div>
  );
}
Component.displayName = 'StatefulSetListPage';

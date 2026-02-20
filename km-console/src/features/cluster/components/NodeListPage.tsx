import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { queryKeys } from '@/lib/query/queryKeys';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { NodeList } from './NodeList';
import { clusterApi } from '../api/clusterApi';

export function Component() {
  const { t } = useTranslation();
  const { clusterId } = useParams<{ clusterId: string }>();
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.clusters.nodes(clusterId ?? ''),
    queryFn: () => clusterApi.listNodes(clusterId ?? ''),
    enabled: !!clusterId,
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('cluster.nodes')}</h1>
      <NodeList nodes={data?.items ?? []} />
    </div>
  );
}

Component.displayName = 'NodeListPage';

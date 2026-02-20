import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { PodDetail } from './PodDetail';
import { workloadApi } from '../api/workloadApi';

export function Component() {
  const { namespace, name } = useParams<{ namespace: string; name: string }>();
  const clusterId = useClusterStore((s) => s.currentClusterId);

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.resources.detail(clusterId ?? '', 'pods', namespace ?? '', name ?? ''),
    queryFn: () => workloadApi.getPod(clusterId!, namespace!, name!),
    enabled: !!clusterId && !!namespace && !!name,
  });

  if (isLoading || !data) return <LoadingSkeleton type="detail" />;

  return <PodDetail pod={data} clusterId={clusterId!} />;
}
Component.displayName = 'PodDetailPage';

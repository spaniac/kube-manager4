import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { workloadApi } from '../api/workloadApi';

export function usePodList() {
  const clusterId = useClusterStore((s) => s.currentClusterId);
  const namespace = useClusterStore((s) => s.currentNamespace);

  return useQuery({
    queryKey: queryKeys.resources.list(clusterId ?? '', 'pods', namespace),
    queryFn: () => workloadApi.listPods(clusterId!, namespace),
    enabled: !!clusterId,
  });
}

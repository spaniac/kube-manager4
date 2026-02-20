import { useQuery } from '@tanstack/react-query';
import { queryKeys, type ClusterFilters } from '@/lib/query/queryKeys';
import { clusterApi } from '../api/clusterApi';

export function useClusterList(filters?: ClusterFilters) {
  return useQuery({
    queryKey: queryKeys.clusters.list(filters ?? {}),
    queryFn: () => clusterApi.list(filters),
  });
}

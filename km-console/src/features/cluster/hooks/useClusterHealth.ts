import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { clusterApi } from '../api/clusterApi';

export function useClusterHealth(clusterId: string) {
  return useQuery({
    queryKey: queryKeys.clusters.health(clusterId),
    queryFn: () => clusterApi.healthCheck(clusterId),
    enabled: !!clusterId,
    refetchInterval: 60_000,
  });
}

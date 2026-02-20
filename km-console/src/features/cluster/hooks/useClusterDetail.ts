import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { clusterApi } from '../api/clusterApi';

export function useClusterDetail(clusterId: string) {
  return useQuery({
    queryKey: queryKeys.clusters.detail(clusterId),
    queryFn: () => clusterApi.getById(clusterId),
    enabled: !!clusterId,
  });
}

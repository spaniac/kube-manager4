import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { DeploymentDetail } from './DeploymentDetail';
import { workloadApi } from '../api/workloadApi';

export function Component() {
  const { namespace, name } = useParams<{ namespace: string; name: string }>();
  const clusterId = useClusterStore((s) => s.currentClusterId);

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.resources.detail(
      clusterId ?? '',
      'deployments',
      namespace ?? '',
      name ?? '',
    ),
    queryFn: () => workloadApi.getDeployment(clusterId!, namespace!, name!),
    enabled: !!clusterId && !!namespace && !!name,
  });

  if (isLoading || !data) return <LoadingSkeleton type="detail" />;

  return <DeploymentDetail deployment={data} />;
}
Component.displayName = 'DeploymentDetailPage';

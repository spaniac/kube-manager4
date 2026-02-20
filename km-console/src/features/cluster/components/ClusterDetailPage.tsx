import { useParams } from 'react-router-dom';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { ClusterDetail } from './ClusterDetail';
import { useClusterDetail } from '../hooks/useClusterDetail';
import { useClusterHealth } from '../hooks/useClusterHealth';

export function Component() {
  const { clusterId } = useParams<{ clusterId: string }>();
  const { data: cluster, isLoading } = useClusterDetail(clusterId ?? '');
  const { data: health, isLoading: healthLoading } = useClusterHealth(clusterId ?? '');

  if (isLoading || !cluster) return <LoadingSkeleton type="detail" />;

  return <ClusterDetail cluster={cluster} health={health} healthLoading={healthLoading} />;
}

Component.displayName = 'ClusterDetailPage';

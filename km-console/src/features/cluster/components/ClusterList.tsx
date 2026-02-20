import { useNavigate } from 'react-router-dom';
import { useClusterStore } from '@/stores/clusterStore';
import { ClusterCard } from './ClusterCard';
import type { ClusterInfo } from '../types/cluster';

type ClusterListProps = {
  clusters: ClusterInfo[];
};

export function ClusterList({ clusters }: ClusterListProps) {
  const navigate = useNavigate();
  const currentClusterId = useClusterStore((s) => s.currentClusterId);
  const setCluster = useClusterStore((s) => s.setCluster);

  function handleSelect(clusterId: string) {
    setCluster(clusterId);
    navigate(`/clusters/${clusterId}`);
  }

  return (
    <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
      {clusters.map((cluster) => (
        <ClusterCard
          key={cluster.id}
          cluster={cluster}
          onSelect={handleSelect}
          isActive={currentClusterId === String(cluster.id)}
        />
      ))}
    </div>
  );
}

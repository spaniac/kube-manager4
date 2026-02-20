import { CheckCircle, XCircle, Loader2 } from 'lucide-react';
import type { ClusterHealth } from '../types/cluster';

type ClusterHealthIndicatorProps = {
  health: ClusterHealth | undefined;
  isLoading: boolean;
};

export function ClusterHealthIndicator({ health, isLoading }: ClusterHealthIndicatorProps) {
  if (isLoading) {
    return <Loader2 className="h-5 w-5 animate-spin text-[hsl(var(--muted-foreground))]" />;
  }

  if (!health) return null;

  const checks = [
    { label: 'API Server', healthy: health.apiServerHealthy },
    { label: 'etcd', healthy: health.etcdHealthy },
    { label: 'Scheduler', healthy: health.schedulerHealthy },
    { label: 'Controller Manager', healthy: health.controllerManagerHealthy },
  ];

  return (
    <div className="grid grid-cols-2 gap-3">
      {checks.map((check) => (
        <div key={check.label} className="flex items-center gap-2 text-sm">
          {check.healthy ? (
            <CheckCircle className="h-4 w-4 text-green-500" />
          ) : (
            <XCircle className="h-4 w-4 text-red-500" />
          )}
          <span>{check.label}</span>
        </div>
      ))}
    </div>
  );
}

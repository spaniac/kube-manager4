import { CheckCircle, XCircle, AlertTriangle, Loader2 } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { ClusterHealth } from '../types/cluster';

type ClusterHealthIndicatorProps = {
  health: ClusterHealth | undefined;
  isLoading: boolean;
};

export function ClusterHealthIndicator({ health, isLoading }: ClusterHealthIndicatorProps) {
  const { t } = useTranslation();

  if (isLoading) {
    return <Loader2 className="h-5 w-5 animate-spin text-[hsl(var(--muted-foreground))]" />;
  }

  if (!health) return null;

  const statusConfig: Record<string, { icon: typeof CheckCircle; color: string; label: string }> = {
    CONNECTED: { icon: CheckCircle, color: 'text-green-500', label: t('cluster.statusConnected') },
    DEGRADED: { icon: AlertTriangle, color: 'text-yellow-500', label: t('cluster.statusDegraded') },
    DISCONNECTED: { icon: XCircle, color: 'text-red-500', label: t('cluster.statusDisconnected') },
    PENDING: { icon: Loader2, color: 'text-blue-500', label: t('cluster.statusPending') },
  };

  const defaultConfig = { icon: XCircle, color: 'text-red-500', label: t('cluster.statusDisconnected') };
  const config = statusConfig[health.status] ?? defaultConfig;
  const Icon = config.icon;

  const details = [
    { label: t('cluster.version'), value: health.version },
    { label: t('cluster.nodeCount'), value: String(health.nodeCount) },
    { label: 'API Server', value: health.apiServerUrl ?? '-' },
  ];

  return (
    <div className="space-y-3">
      <div className="flex items-center gap-2">
        <Icon className={`h-5 w-5 ${config.color}`} />
        <span className="font-medium">{config.label}</span>
      </div>
      <div className="space-y-1">
        {details.map((d) => (
          <div key={d.label} className="flex justify-between text-sm">
            <span className="text-[hsl(var(--muted-foreground))]">{d.label}</span>
            <span>{d.value}</span>
          </div>
        ))}
      </div>
    </div>
  );
}

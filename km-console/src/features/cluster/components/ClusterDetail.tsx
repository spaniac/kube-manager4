import { useTranslation } from 'react-i18next';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { ClusterHealthIndicator } from './ClusterHealthIndicator';
import { formatAge } from '@/lib/utils/format';
import type { ClusterInfo, ClusterHealth } from '../types/cluster';

type ClusterDetailProps = {
  cluster: ClusterInfo;
  health?: ClusterHealth;
  healthLoading: boolean;
};

export function ClusterDetail({ cluster, health, healthLoading }: ClusterDetailProps) {
  const { t } = useTranslation();

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold">{cluster.displayName || cluster.name}</h2>
          <p className="text-sm text-[hsl(var(--muted-foreground))]">{cluster.name}</p>
        </div>
        <StatusBadge status={cluster.status} />
      </div>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle className="text-base">{t('cluster.detail')}</CardTitle>
          </CardHeader>
          <CardContent className="space-y-2 text-sm">
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">{t('cluster.version')}</span>
              <span>{cluster.version}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">{t('cluster.nodeCount')}</span>
              <span>{cluster.nodeCount}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">
                {t('cluster.connectionType')}
              </span>
              <span>{cluster.connectionType}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">{t('cluster.type')}</span>
              <span>{cluster.type}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">{t('common.age')}</span>
              <span>{formatAge(cluster.createdAt)}</span>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="text-base">{t('cluster.health')}</CardTitle>
          </CardHeader>
          <CardContent>
            <ClusterHealthIndicator health={health} isLoading={healthLoading} />
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

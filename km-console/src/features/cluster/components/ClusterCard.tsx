import { Server } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { cn } from '@/lib/utils/cn';
import { formatAge } from '@/lib/utils/format';
import type { ClusterInfo } from '../types/cluster';

type ClusterCardProps = {
  cluster: ClusterInfo;
  onSelect: (clusterId: string) => void;
  isActive?: boolean;
};

export function ClusterCard({ cluster, onSelect, isActive = false }: ClusterCardProps) {
  const { t } = useTranslation();

  return (
    <Card
      className={cn(
        'cursor-pointer transition-colors hover:shadow-md',
        isActive && 'border-[hsl(var(--primary))]',
      )}
      onClick={() => onSelect(String(cluster.id))}
    >
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="flex items-center gap-2 text-base">
          <Server className="h-4 w-4" />
          {cluster.displayName || cluster.name}
        </CardTitle>
        <StatusBadge status={cluster.status} />
      </CardHeader>
      <CardContent>
        <div className="grid grid-cols-2 gap-2 text-sm text-[hsl(var(--muted-foreground))]">
          <div>
            <span className="font-medium">{t('cluster.version')}:</span> {cluster.version}
          </div>
          <div>
            <span className="font-medium">{t('cluster.nodeCount')}:</span> {cluster.nodeCount}
          </div>
          <div>
            <span className="font-medium">{t('cluster.type')}:</span> {cluster.type}
          </div>
          <div>
            <span className="font-medium">{t('common.createdAt')}:</span> {formatAge(cluster.createdAt)}
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

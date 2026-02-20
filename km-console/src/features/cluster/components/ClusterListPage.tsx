import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '@/components/ui/button';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { ClusterList } from './ClusterList';
import { useClusterList } from '../hooks/useClusterList';

export function Component() {
  const { t } = useTranslation();
  const { data, isLoading, error } = useClusterList();

  if (isLoading) return <LoadingSkeleton type="card-grid" />;
  if (error) return <div className="text-[hsl(var(--destructive))]">{t('error.generic')}</div>;
  if (!data?.items.length) {
    return (
      <EmptyState
        title={t('cluster.noCluster')}
        action={
          <Button asChild>
            <Link to="/clusters/register">{t('cluster.register')}</Link>
          </Button>
        }
      />
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('cluster.title')}</h1>
        <Button asChild>
          <Link to="/clusters/register">{t('cluster.register')}</Link>
        </Button>
      </div>
      <ClusterList clusters={data.items} />
    </div>
  );
}

Component.displayName = 'ClusterListPage';

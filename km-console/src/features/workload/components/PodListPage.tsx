import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { PodList } from './PodList';
import { usePodList } from '../hooks/usePodList';

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { data, isLoading } = usePodList();

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('workload.pod.title')}</h1>
      {data?.items.length ? (
        <PodList
          pods={data.items}
          onSelect={(p) => navigate(`/workloads/pods/${p.metadata.namespace}/${p.metadata.name}`)}
        />
      ) : (
        <EmptyState title={t('common.noData')} />
      )}
    </div>
  );
}
Component.displayName = 'PodListPage';

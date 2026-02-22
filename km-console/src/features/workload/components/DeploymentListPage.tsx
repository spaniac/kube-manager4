import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { DeploymentList } from './DeploymentList';
import { useDeploymentList } from '../hooks/useDeploymentList';

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { data, isLoading } = useDeploymentList();

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('workload.deployment.title')}</h1>
      {data?.items.length ? (
        <DeploymentList
          deployments={data.items}
          onSelect={(d) =>
            navigate(`/workloads/deployments/${d.metadata.namespace}/${d.metadata.name}`)
          }
        />
      ) : (
        <EmptyState title={t('common.noData')} />
      )}
    </div>
  );
}
Component.displayName = 'DeploymentListPage';

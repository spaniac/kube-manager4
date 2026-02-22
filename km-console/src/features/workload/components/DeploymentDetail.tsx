import { useTranslation } from 'react-i18next';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import { getDeploymentReadyCount } from '@/lib/utils/k8s';

type DeploymentDetailProps = {
  deployment: K8sDeployment;
};

export function DeploymentDetail({ deployment }: DeploymentDetailProps) {
  const { t } = useTranslation();

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold">{deployment.metadata.name}</h2>
          <p className="text-sm text-[hsl(var(--muted-foreground))]">
            {deployment.metadata.namespace}
          </p>
        </div>
        <StatusBadge
          status={
            deployment.status?.availableReplicas != null &&
            deployment.status.availableReplicas === deployment.spec.replicas
              ? 'Available'
              : 'Progressing'
          }
        />
      </div>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle className="text-base">{t('common.overview')}</CardTitle>
          </CardHeader>
          <CardContent className="space-y-2 text-sm">
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">{t('workload.deployment.ready')}</span>
              <span>{getDeploymentReadyCount(deployment)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">{t('workload.deployment.strategy')}</span>
              <span>{deployment.spec.strategy?.type ?? 'RollingUpdate'}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-[hsl(var(--muted-foreground))]">{t('common.createdAt')}</span>
              <span>{formatAge(deployment.metadata.creationTimestamp)}</span>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="text-base">{t('common.labels')}</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="flex flex-wrap gap-1">
              {Object.entries(deployment.metadata.labels ?? {}).map(([key, value]) => (
                <span key={key} className="rounded bg-[hsl(var(--muted))] px-2 py-0.5 text-xs">
                  {key}={value}
                </span>
              ))}
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

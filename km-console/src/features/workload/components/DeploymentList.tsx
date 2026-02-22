import type { ColumnDef } from '@tanstack/react-table';
import { useTranslation } from 'react-i18next';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import { getDeploymentReadyCount } from '@/lib/utils/k8s';

type DeploymentListProps = {
  deployments: K8sDeployment[];
  onSelect?: (deployment: K8sDeployment) => void;
};

function getDeploymentStatus(d: K8sDeployment): string {
  const conditions = d.status?.conditions ?? [];
  for (const c of conditions) {
    if (c.type === 'Available' && c.status === 'True') return 'Available';
    if (c.type === 'Progressing' && c.status === 'True') return 'Progressing';
  }
  if ((d.status?.unavailableReplicas ?? 0) > 0) return 'Unavailable';
  return 'Unknown';
}

export function DeploymentList({ deployments, onSelect }: DeploymentListProps) {
  const { t } = useTranslation();

  const columns: ColumnDef<K8sDeployment, unknown>[] = [
    { accessorFn: (row) => row.metadata.name, header: t('common.name'), id: 'name' },
    { accessorFn: (row) => row.metadata.namespace, header: t('common.namespace'), id: 'namespace' },
    {
      id: 'ready',
      header: t('workload.deployment.ready'),
      cell: ({ row }) => getDeploymentReadyCount(row.original),
    },
    {
      id: 'status',
      header: t('common.status'),
      cell: ({ row }) => <StatusBadge status={getDeploymentStatus(row.original)} />,
    },
    {
      id: 'age',
      header: t('common.createdAt'),
      cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
    },
  ];

  return <ResourceTable data={deployments} columns={columns} onRowClick={onSelect} />;
}

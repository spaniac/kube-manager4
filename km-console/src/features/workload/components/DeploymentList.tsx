import type { ColumnDef } from '@tanstack/react-table';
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

const columns: ColumnDef<K8sDeployment, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  {
    id: 'ready',
    header: 'Ready',
    cell: ({ row }) => getDeploymentReadyCount(row.original),
  },
  {
    id: 'status',
    header: '상태',
    cell: ({ row }) => <StatusBadge status={getDeploymentStatus(row.original)} />,
  },
  {
    id: 'age',
    header: 'Age',
    cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
  },
];

export function DeploymentList({ deployments, onSelect }: DeploymentListProps) {
  return <ResourceTable data={deployments} columns={columns} onRowClick={onSelect} />;
}

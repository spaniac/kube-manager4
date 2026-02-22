import type { ColumnDef } from '@tanstack/react-table';
import { useTranslation } from 'react-i18next';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import { getPodStatus, getPodReadyCount, getPodRestartCount } from '@/lib/utils/k8s';

type PodListProps = {
  pods: K8sPod[];
  onSelect?: (pod: K8sPod) => void;
};

export function PodList({ pods, onSelect }: PodListProps) {
  const { t } = useTranslation();

  const columns: ColumnDef<K8sPod, unknown>[] = [
    { accessorFn: (row) => row.metadata.name, header: t('common.name'), id: 'name' },
    { accessorFn: (row) => row.metadata.namespace, header: t('common.namespace'), id: 'namespace' },
    {
      id: 'ready',
      header: t('common.ready'),
      cell: ({ row }) => getPodReadyCount(row.original),
    },
    {
      id: 'status',
      header: t('common.status'),
      cell: ({ row }) => <StatusBadge status={getPodStatus(row.original)} />,
    },
    {
      id: 'restarts',
      header: t('workload.pod.restarts'),
      cell: ({ row }) => getPodRestartCount(row.original),
    },
    {
      accessorFn: (row) => row.spec.nodeName,
      header: t('workload.pod.node'),
      id: 'node',
    },
    {
      id: 'age',
      header: t('common.createdAt'),
      cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
    },
  ];

  return <ResourceTable data={pods} columns={columns} onRowClick={onSelect} />;
}

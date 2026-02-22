import type { ColumnDef } from '@tanstack/react-table';
import { useTranslation } from 'react-i18next';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { formatAge } from '@/lib/utils/format';
import { getDaemonSetReadyCount } from '@/lib/utils/k8s';

type DaemonSetListProps = { daemonSets: K8sDaemonSet[] };

export function DaemonSetList({ daemonSets }: DaemonSetListProps) {
  const { t } = useTranslation();

  const columns: ColumnDef<K8sDaemonSet, unknown>[] = [
    { accessorFn: (row) => row.metadata.name, header: t('common.name'), id: 'name' },
    { accessorFn: (row) => row.metadata.namespace, header: t('common.namespace'), id: 'namespace' },
    { id: 'ready', header: t('common.ready'), cell: ({ row }) => getDaemonSetReadyCount(row.original) },
    {
      id: 'age',
      header: t('common.createdAt'),
      cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
    },
  ];

  return <ResourceTable data={daemonSets} columns={columns} />;
}

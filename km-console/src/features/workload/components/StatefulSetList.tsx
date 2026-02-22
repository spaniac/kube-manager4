import type { ColumnDef } from '@tanstack/react-table';
import { useTranslation } from 'react-i18next';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { formatAge } from '@/lib/utils/format';
import { getStatefulSetReadyCount } from '@/lib/utils/k8s';

type StatefulSetListProps = { statefulSets: K8sStatefulSet[] };

export function StatefulSetList({ statefulSets }: StatefulSetListProps) {
  const { t } = useTranslation();

  const columns: ColumnDef<K8sStatefulSet, unknown>[] = [
    { accessorFn: (row) => row.metadata.name, header: t('common.name'), id: 'name' },
    { accessorFn: (row) => row.metadata.namespace, header: t('common.namespace'), id: 'namespace' },
    { id: 'ready', header: t('common.ready'), cell: ({ row }) => getStatefulSetReadyCount(row.original) },
    {
      id: 'age',
      header: t('common.createdAt'),
      cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
    },
  ];

  return <ResourceTable data={statefulSets} columns={columns} />;
}

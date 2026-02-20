import type { ColumnDef } from '@tanstack/react-table';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { formatAge } from '@/lib/utils/format';
import { getStatefulSetReadyCount } from '@/lib/utils/k8s';

type StatefulSetListProps = { statefulSets: K8sStatefulSet[] };

const columns: ColumnDef<K8sStatefulSet, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  { id: 'ready', header: 'Ready', cell: ({ row }) => getStatefulSetReadyCount(row.original) },
  { id: 'age', header: 'Age', cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp) },
];

export function StatefulSetList({ statefulSets }: StatefulSetListProps) {
  return <ResourceTable data={statefulSets} columns={columns} />;
}

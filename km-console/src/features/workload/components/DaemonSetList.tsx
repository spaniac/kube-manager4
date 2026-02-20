import type { ColumnDef } from '@tanstack/react-table';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { formatAge } from '@/lib/utils/format';
import { getDaemonSetReadyCount } from '@/lib/utils/k8s';

type DaemonSetListProps = { daemonSets: K8sDaemonSet[] };

const columns: ColumnDef<K8sDaemonSet, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  { id: 'ready', header: 'Ready', cell: ({ row }) => getDaemonSetReadyCount(row.original) },
  { id: 'age', header: 'Age', cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp) },
];

export function DaemonSetList({ daemonSets }: DaemonSetListProps) {
  return <ResourceTable data={daemonSets} columns={columns} />;
}

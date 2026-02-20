import type { ColumnDef } from '@tanstack/react-table';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import { getPodStatus, getPodReadyCount, getPodRestartCount } from '@/lib/utils/k8s';

type PodListProps = {
  pods: K8sPod[];
  onSelect?: (pod: K8sPod) => void;
};

const columns: ColumnDef<K8sPod, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  {
    id: 'ready',
    header: 'Ready',
    cell: ({ row }) => getPodReadyCount(row.original),
  },
  {
    id: 'status',
    header: '상태',
    cell: ({ row }) => <StatusBadge status={getPodStatus(row.original)} />,
  },
  {
    id: 'restarts',
    header: '재시작',
    cell: ({ row }) => getPodRestartCount(row.original),
  },
  {
    accessorFn: (row) => row.spec.nodeName,
    header: '노드',
    id: 'node',
  },
  {
    id: 'age',
    header: 'Age',
    cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
  },
];

export function PodList({ pods, onSelect }: PodListProps) {
  return <ResourceTable data={pods} columns={columns} onRowClick={onSelect} />;
}

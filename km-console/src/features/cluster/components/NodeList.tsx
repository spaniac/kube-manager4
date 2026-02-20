import type { ColumnDef } from '@tanstack/react-table';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import type { NodeInfo } from '../types/cluster';

type NodeListProps = {
  nodes: NodeInfo[];
};

const columns: ColumnDef<NodeInfo, unknown>[] = [
  { accessorKey: 'name', header: '이름' },
  {
    accessorKey: 'status',
    header: '상태',
    cell: ({ getValue }) => <StatusBadge status={getValue() as string} />,
  },
  {
    accessorKey: 'roles',
    header: '역할',
    cell: ({ getValue }) => (getValue() as string[]).join(', '),
  },
  { accessorKey: 'kubeletVersion', header: '버전' },
  { accessorKey: 'osImage', header: 'OS' },
  {
    accessorKey: 'createdAt',
    header: 'Age',
    cell: ({ getValue }) => formatAge(getValue() as string),
  },
];

export function NodeList({ nodes }: NodeListProps) {
  return <ResourceTable data={nodes} columns={columns} />;
}

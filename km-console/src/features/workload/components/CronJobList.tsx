import type { ColumnDef } from '@tanstack/react-table';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';

type CronJobListProps = { cronJobs: K8sCronJob[] };

const columns: ColumnDef<K8sCronJob, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  { accessorFn: (row) => row.spec.schedule, header: '스케줄', id: 'schedule' },
  { id: 'suspend', header: '상태', cell: ({ row }) => <StatusBadge status={row.original.spec.suspend ? 'Pending' : 'Running'} /> },
  { id: 'active', header: 'Active', cell: ({ row }) => row.original.status?.active?.length ?? 0 },
  { id: 'age', header: 'Age', cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp) },
];

export function CronJobList({ cronJobs }: CronJobListProps) {
  return <ResourceTable data={cronJobs} columns={columns} />;
}

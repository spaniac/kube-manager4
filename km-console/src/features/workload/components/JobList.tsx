import type { ColumnDef } from '@tanstack/react-table';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import { getJobStatus } from '@/lib/utils/k8s';

type JobListProps = { jobs: K8sJob[] };

const columns: ColumnDef<K8sJob, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  { id: 'status', header: '상태', cell: ({ row }) => <StatusBadge status={getJobStatus(row.original)} /> },
  { id: 'completions', header: 'Completions', cell: ({ row }) => `${row.original.status?.succeeded ?? 0}/${row.original.spec.completions ?? 1}` },
  { id: 'age', header: 'Age', cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp) },
];

export function JobList({ jobs }: JobListProps) {
  return <ResourceTable data={jobs} columns={columns} />;
}

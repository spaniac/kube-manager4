import type { ColumnDef } from '@tanstack/react-table';
import { useTranslation } from 'react-i18next';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import { getJobStatus } from '@/lib/utils/k8s';

type JobListProps = { jobs: K8sJob[] };

export function JobList({ jobs }: JobListProps) {
  const { t } = useTranslation();

  const columns: ColumnDef<K8sJob, unknown>[] = [
    { accessorFn: (row) => row.metadata.name, header: t('common.name'), id: 'name' },
    { accessorFn: (row) => row.metadata.namespace, header: t('common.namespace'), id: 'namespace' },
    {
      id: 'status',
      header: t('common.status'),
      cell: ({ row }) => <StatusBadge status={getJobStatus(row.original)} />,
    },
    {
      id: 'completions',
      header: t('workload.job.completions'),
      cell: ({ row }) =>
        `${row.original.status?.succeeded ?? 0}/${row.original.spec.completions ?? 1}`,
    },
    {
      id: 'age',
      header: t('common.createdAt'),
      cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
    },
  ];

  return <ResourceTable data={jobs} columns={columns} />;
}

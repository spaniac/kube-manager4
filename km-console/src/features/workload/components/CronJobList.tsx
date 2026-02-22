import type { ColumnDef } from '@tanstack/react-table';
import { useTranslation } from 'react-i18next';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';

type CronJobListProps = { cronJobs: K8sCronJob[] };

export function CronJobList({ cronJobs }: CronJobListProps) {
  const { t } = useTranslation();

  const columns: ColumnDef<K8sCronJob, unknown>[] = [
    { accessorFn: (row) => row.metadata.name, header: t('common.name'), id: 'name' },
    { accessorFn: (row) => row.metadata.namespace, header: t('common.namespace'), id: 'namespace' },
    { accessorFn: (row) => row.spec.schedule, header: t('workload.cronjob.schedule'), id: 'schedule' },
    {
      id: 'suspend',
      header: t('common.status'),
      cell: ({ row }) => <StatusBadge status={row.original.spec.suspend ? 'Pending' : 'Running'} />,
    },
    { id: 'active', header: t('workload.cronjob.active'), cell: ({ row }) => row.original.status?.active?.length ?? 0 },
    {
      id: 'age',
      header: t('common.createdAt'),
      cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
    },
  ];

  return <ResourceTable data={cronJobs} columns={columns} />;
}

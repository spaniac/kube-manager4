import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import type { ColumnDef } from '@tanstack/react-table';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { formatAge } from '@/lib/utils/format';
import { storageApi } from '../api/storageApi';

export function Component() {
  const { t } = useTranslation();
  const clusterId = useClusterStore((s) => s.currentClusterId);

  const columns: ColumnDef<K8sPersistentVolume, unknown>[] = [
    { accessorFn: (row) => row.metadata.name, header: t('common.name'), id: 'name' },
    { accessorFn: (row) => row.spec.capacity.storage, header: t('storage.capacity'), id: 'capacity' },
    {
      id: 'accessModes',
      header: t('storage.accessModes'),
      cell: ({ row }) => row.original.spec.accessModes.join(', '),
    },
    {
      id: 'status',
      header: t('common.status'),
      cell: ({ row }) => <StatusBadge status={row.original.status?.phase ?? 'Unknown'} />,
    },
    { accessorFn: (row) => row.spec.storageClassName, header: t('storage.storageClass'), id: 'storageClass' },
    {
      id: 'age',
      header: t('common.createdAt'),
      cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp),
    },
  ];
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.resources.byKind(clusterId ?? '', 'persistent-volumes'),
    queryFn: () => storageApi.listPVs(clusterId!),
    enabled: !!clusterId,
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('nav.persistentVolumes')}</h1>
      {data?.items.length ? (
        <ResourceTable data={data.items} columns={columns} />
      ) : (
        <EmptyState title={t('common.noData')} />
      )}
    </div>
  );
}
Component.displayName = 'PVListPage';

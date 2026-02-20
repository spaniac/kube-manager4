import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import type { ColumnDef } from '@tanstack/react-table';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { formatAge } from '@/lib/utils/format';
import { configApi } from '../api/configApi';

const columns: ColumnDef<K8sSecret, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  { accessorFn: (row) => row.type, header: '유형', id: 'type' },
  { id: 'keys', header: '키 수', cell: ({ row }) => Object.keys(row.original.data ?? {}).length },
  { id: 'age', header: 'Age', cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp) },
];

export function Component() {
  const { t } = useTranslation();
  const clusterId = useClusterStore((s) => s.currentClusterId);
  const namespace = useClusterStore((s) => s.currentNamespace);
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.resources.list(clusterId ?? '', 'secrets', namespace),
    queryFn: () => configApi.listSecrets(clusterId!, namespace),
    enabled: !!clusterId,
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('nav.secrets')}</h1>
      {data?.items.length ? <ResourceTable data={data.items} columns={columns} /> : <EmptyState title={t('common.noData')} />}
    </div>
  );
}
Component.displayName = 'SecretListPage';

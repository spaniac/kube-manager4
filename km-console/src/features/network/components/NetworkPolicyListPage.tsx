import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import type { ColumnDef } from '@tanstack/react-table';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { formatAge } from '@/lib/utils/format';
import { networkApi } from '../api/networkApi';

const columns: ColumnDef<K8sNetworkPolicy, unknown>[] = [
  { accessorFn: (row) => row.metadata.name, header: '이름', id: 'name' },
  { accessorFn: (row) => row.metadata.namespace, header: '네임스페이스', id: 'namespace' },
  { id: 'policyTypes', header: '유형', cell: ({ row }) => (row.original.spec.policyTypes ?? []).join(', ') },
  { id: 'age', header: 'Age', cell: ({ row }) => formatAge(row.original.metadata.creationTimestamp) },
];

export function Component() {
  const { t } = useTranslation();
  const clusterId = useClusterStore((s) => s.currentClusterId);
  const namespace = useClusterStore((s) => s.currentNamespace);
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.resources.list(clusterId ?? '', 'network-policies', namespace),
    queryFn: () => networkApi.listNetworkPolicies(clusterId!, namespace),
    enabled: !!clusterId,
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('nav.networkPolicies')}</h1>
      {data?.items.length ? <ResourceTable data={data.items} columns={columns} /> : <EmptyState title={t('common.noData')} />}
    </div>
  );
}
Component.displayName = 'NetworkPolicyListPage';

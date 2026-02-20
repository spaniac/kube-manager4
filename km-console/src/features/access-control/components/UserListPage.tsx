import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import type { ColumnDef } from '@tanstack/react-table';
import { queryKeys } from '@/lib/query/queryKeys';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { accessControlApi } from '../api/accessControlApi';
import type { UserListItem } from '../types/accessControl';

const columns: ColumnDef<UserListItem, unknown>[] = [
  { accessorKey: 'username', header: '사용자명' },
  { accessorKey: 'email', header: '이메일' },
  { accessorKey: 'displayName', header: '표시 이름' },
  { id: 'status', header: '상태', cell: ({ row }) => <StatusBadge status={row.original.status} /> },
  { id: 'roles', header: '역할', cell: ({ row }) => row.original.roles.join(', ') },
];

export function Component() {
  const { t } = useTranslation();
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.user.list(),
    queryFn: () => accessControlApi.listUsers(),
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('nav.users')}</h1>
      {data?.items.length ? <ResourceTable data={data.items} columns={columns} /> : <EmptyState title={t('common.noData')} />}
    </div>
  );
}
Component.displayName = 'UserListPage';

import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import type { ColumnDef } from '@tanstack/react-table';
import { queryKeys } from '@/lib/query/queryKeys';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { Badge } from '@/components/ui/badge';
import { accessControlApi } from '../api/accessControlApi';
import type { Role } from '../types/accessControl';

const columns: ColumnDef<Role, unknown>[] = [
  { accessorKey: 'name', header: '이름' },
  { accessorKey: 'displayName', header: '표시 이름' },
  { accessorKey: 'description', header: '설명' },
  { id: 'system', header: '유형', cell: ({ row }) => row.original.isSystem ? <Badge variant="secondary">시스템</Badge> : <Badge variant="outline">사용자</Badge> },
  { id: 'permissions', header: '권한 수', cell: ({ row }) => row.original.permissions.length },
];

export function Component() {
  const { t } = useTranslation();
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.roles.list(),
    queryFn: () => accessControlApi.listRoles(),
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('nav.roles')}</h1>
      {data?.items.length ? <ResourceTable data={data.items} columns={columns} /> : <EmptyState title={t('common.noData')} />}
    </div>
  );
}
Component.displayName = 'RoleListPage';

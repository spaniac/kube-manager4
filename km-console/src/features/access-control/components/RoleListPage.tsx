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

export function Component() {
  const { t } = useTranslation();

  const columns: ColumnDef<Role, unknown>[] = [
    { accessorKey: 'name', header: t('common.name') },
    { accessorKey: 'displayName', header: t('accessControl.roleDisplayName') },
    { accessorKey: 'description', header: t('common.description') },
    {
      id: 'system',
      header: t('common.type'),
      cell: ({ row }) =>
        row.original.isSystem ? (
          <Badge variant="secondary">{t('accessControl.roleTypeSystem')}</Badge>
        ) : (
          <Badge variant="outline">{t('accessControl.roleTypeCustom')}</Badge>
        ),
    },
    { id: 'permissions', header: t('accessControl.permissionCount'), cell: ({ row }) => row.original.permissions.length },
  ];
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.roles.list(),
    queryFn: () => accessControlApi.listRoles(),
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{t('nav.roles')}</h1>
      {data?.items.length ? (
        <ResourceTable data={data.items} columns={columns} />
      ) : (
        <EmptyState title={t('common.noData')} />
      )}
    </div>
  );
}
Component.displayName = 'RoleListPage';

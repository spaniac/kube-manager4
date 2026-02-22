import type { ColumnDef } from '@tanstack/react-table';
import { useTranslation } from 'react-i18next';
import { ResourceTable } from '@/components/shared/ResourceTable';
import { StatusBadge } from '@/components/shared/StatusBadge';
import type { NodeInfo } from '../types/cluster';

type NodeListProps = {
  nodes: NodeInfo[];
};

export function NodeList({ nodes }: NodeListProps) {
  const { t } = useTranslation();

  const columns: ColumnDef<NodeInfo, unknown>[] = [
    { accessorKey: 'name', header: t('common.name') },
    {
      accessorKey: 'status',
      header: t('common.status'),
      cell: ({ getValue }) => <StatusBadge status={getValue() as string} />,
    },
    {
      accessorKey: 'roles',
      header: t('cluster.nodeRoles'),
      cell: ({ getValue }) => (getValue() as string[]).join(', '),
    },
    { accessorKey: 'kubeletVersion', header: t('cluster.version') },
    { accessorKey: 'osImage', header: 'OS' },
  ];

  return <ResourceTable data={nodes} columns={columns} />;
}

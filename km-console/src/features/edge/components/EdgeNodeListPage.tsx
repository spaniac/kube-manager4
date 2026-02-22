import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Plus } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { formatAge } from '@/lib/utils/format';
import { edgeApi } from '../api/edgeApi';
import { EdgeNodeOnboardDialog } from './EdgeNodeOnboardDialog';
import type { EdgeNodeStatus } from '../types/edge';

function NodeStatusBadge({ status }: { status: EdgeNodeStatus }) {
  const variantMap: Record<EdgeNodeStatus, 'default' | 'secondary' | 'destructive' | 'outline'> = {
    ONLINE: 'secondary',
    OFFLINE: 'destructive',
    UNKNOWN: 'outline',
  };
  return <Badge variant={variantMap[status]}>{status}</Badge>;
}

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [showOnboardDialog, setShowOnboardDialog] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: ['edge', 'nodes'],
    queryFn: () => edgeApi.listNodes(),
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const nodes = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('edge.nodes.title')}</h1>
        <Button onClick={() => setShowOnboardDialog(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('edge.nodes.onboard')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('edge.nodes.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {nodes.length === 0 ? (
            <EmptyState
              title={t('edge.nodes.empty')}
              description={t('edge.nodes.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('common.status')}</TableHead>
                  <TableHead>{t('edge.nodes.arch')}</TableHead>
                  <TableHead>{t('edge.nodes.os')}</TableHead>
                  <TableHead>{t('edge.nodes.kubeletVersion')}</TableHead>
                  <TableHead>{t('edge.nodes.lastHeartbeat')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {nodes.map((node) => (
                  <TableRow
                    key={node.name}
                    className="cursor-pointer"
                    onClick={() => navigate(`/edge/nodes/${node.name}`)}
                  >
                    <TableCell className="font-medium">{node.name}</TableCell>
                    <TableCell>
                      <NodeStatusBadge status={node.status} />
                    </TableCell>
                    <TableCell>{node.architecture}</TableCell>
                    <TableCell>{node.os}</TableCell>
                    <TableCell>{node.kubeletVersion}</TableCell>
                    <TableCell>
                      {node.lastHeartbeat ? formatAge(node.lastHeartbeat) : '-'}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      <EdgeNodeOnboardDialog open={showOnboardDialog} onOpenChange={setShowOnboardDialog} />
    </div>
  );
}

Component.displayName = 'EdgeNodeListPage';

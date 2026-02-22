import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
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
import { edgeApi } from '../api/edgeApi';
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
  const { nodeName } = useParams<{ nodeName: string }>();
  const navigate = useNavigate();

  const { data: node, isLoading } = useQuery({
    queryKey: ['edge', 'nodes', nodeName],
    queryFn: () => edgeApi.getNode(nodeName!),
    enabled: !!nodeName,
  });

  const { data: devicesData } = useQuery({
    queryKey: ['edge', 'devices', { node: nodeName }],
    queryFn: () => edgeApi.listDevices(),
    enabled: !!nodeName,
  });

  if (isLoading) return <LoadingSkeleton type="detail" />;
  if (!node) return null;

  const devices = (devicesData?.items ?? []).filter((d) => d.edgeNodeName === nodeName);

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={() => navigate('/edge/nodes')}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <div className="flex-1">
          <h1 className="text-2xl font-bold">{node.name}</h1>
          <p className="text-sm text-[hsl(var(--muted-foreground))]">{node.region}</p>
        </div>
        <NodeStatusBadge status={node.status} />
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('edge.nodes.info')}</CardTitle>
        </CardHeader>
        <CardContent>
          <dl className="grid grid-cols-2 gap-4 text-sm md:grid-cols-4">
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.arch')}</dt>
              <dd>{node.architecture}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.os')}</dt>
              <dd>{node.os}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('edge.nodes.kubeletVersion')}
              </dt>
              <dd>{node.kubeletVersion}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('edge.nodes.edgeCoreVersion')}
              </dt>
              <dd>{node.edgeCoreVersion}</dd>
            </div>
          </dl>
        </CardContent>
      </Card>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>{t('edge.nodes.capacity')}</CardTitle>
          </CardHeader>
          <CardContent>
            <dl className="grid grid-cols-3 gap-4 text-sm">
              <div>
                <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.cpu')}</dt>
                <dd className="font-mono">{node.capacity.cpu}</dd>
              </div>
              <div>
                <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.memory')}</dt>
                <dd className="font-mono">{node.capacity.memory}</dd>
              </div>
              <div>
                <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.pods')}</dt>
                <dd className="font-mono">{node.capacity.pods}</dd>
              </div>
            </dl>
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <CardTitle>{t('edge.nodes.allocatable')}</CardTitle>
          </CardHeader>
          <CardContent>
            <dl className="grid grid-cols-3 gap-4 text-sm">
              <div>
                <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.cpu')}</dt>
                <dd className="font-mono">{node.allocatable.cpu}</dd>
              </div>
              <div>
                <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.memory')}</dt>
                <dd className="font-mono">{node.allocatable.memory}</dd>
              </div>
              <div>
                <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.nodes.pods')}</dt>
                <dd className="font-mono">{node.allocatable.pods}</dd>
              </div>
            </dl>
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>
            {t('edge.devices.title')} ({devices.length})
          </CardTitle>
        </CardHeader>
        <CardContent>
          {devices.length === 0 ? (
            <EmptyState
              title={t('edge.devices.empty')}
              description={t('edge.devices.emptyOnNode')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('common.status')}</TableHead>
                  <TableHead>{t('edge.devices.model')}</TableHead>
                  <TableHead>{t('common.namespace')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {devices.map((device) => (
                  <TableRow
                    key={device.name}
                    className="cursor-pointer"
                    onClick={() => navigate(`/edge/devices/${device.name}`)}
                  >
                    <TableCell className="font-medium">{device.name}</TableCell>
                    <TableCell>
                      <Badge
                        variant={
                          device.status === 'ONLINE'
                            ? 'secondary'
                            : device.status === 'OFFLINE'
                              ? 'destructive'
                              : 'outline'
                        }
                      >
                        {device.status}
                      </Badge>
                    </TableCell>
                    <TableCell>{device.deviceModelRef}</TableCell>
                    <TableCell>{device.namespace}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>
    </div>
  );
}

Component.displayName = 'EdgeNodeDetailPage';

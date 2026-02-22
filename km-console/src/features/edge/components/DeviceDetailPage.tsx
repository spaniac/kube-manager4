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
import { edgeApi } from '../api/edgeApi';

export function Component() {
  const { t } = useTranslation();
  const { deviceName } = useParams<{ deviceName: string }>();
  const navigate = useNavigate();

  const { data: device, isLoading } = useQuery({
    queryKey: ['edge', 'devices', deviceName],
    queryFn: () => edgeApi.getDevice(deviceName!),
    enabled: !!deviceName,
  });

  if (isLoading) return <LoadingSkeleton type="detail" />;
  if (!device) return null;

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={() => navigate('/edge/devices')}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <div className="flex-1">
          <h1 className="text-2xl font-bold">{device.name}</h1>
          <p className="text-sm text-[hsl(var(--muted-foreground))]">
            {device.deviceModelRef} - {device.edgeNodeName}
          </p>
        </div>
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
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('edge.devices.info')}</CardTitle>
        </CardHeader>
        <CardContent>
          <dl className="grid grid-cols-2 gap-4 text-sm md:grid-cols-3">
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.devices.model')}</dt>
              <dd>{device.deviceModelRef}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('edge.devices.node')}</dt>
              <dd>{device.edgeNodeName}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('common.namespace')}</dt>
              <dd>{device.namespace}</dd>
            </div>
          </dl>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>{t('edge.devices.properties')}</CardTitle>
        </CardHeader>
        <CardContent>
          {device.properties.length === 0 ? (
            <p className="text-sm text-[hsl(var(--muted-foreground))]">
              {t('edge.devices.noProperties')}
            </p>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('edge.devices.propertyName')}</TableHead>
                  <TableHead>{t('edge.devices.desiredValue')}</TableHead>
                  <TableHead>{t('edge.devices.reportedValue')}</TableHead>
                  <TableHead>{t('edge.devices.updatedAt')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {device.properties.map((prop) => (
                  <TableRow key={prop.name}>
                    <TableCell className="font-medium">{prop.name}</TableCell>
                    <TableCell className="font-mono text-xs">{prop.desired}</TableCell>
                    <TableCell className="font-mono text-xs">{prop.reported}</TableCell>
                    <TableCell className="text-xs">
                      {prop.reportedAt ? new Date(prop.reportedAt).toLocaleString() : '-'}
                    </TableCell>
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

Component.displayName = 'DeviceDetailPage';

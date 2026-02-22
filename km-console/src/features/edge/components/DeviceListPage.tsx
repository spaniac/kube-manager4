import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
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

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();

  const { data, isLoading } = useQuery({
    queryKey: ['edge', 'devices'],
    queryFn: () => edgeApi.listDevices(),
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const devices = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('edge.devices.title')}</h1>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('edge.devices.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {devices.length === 0 ? (
            <EmptyState
              title={t('edge.devices.empty')}
              description={t('edge.devices.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('common.status')}</TableHead>
                  <TableHead>{t('edge.devices.model')}</TableHead>
                  <TableHead>{t('edge.devices.node')}</TableHead>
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
                    <TableCell>{device.edgeNodeName}</TableCell>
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

Component.displayName = 'DeviceListPage';

import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { AlertTriangle } from 'lucide-react';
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
import { queryKeys } from '@/lib/query/queryKeys';
import { monitoringApi } from '../api/monitoringApi';
import type { ActiveAlert } from '../types/monitoring';

export function Component() {
  const { t } = useTranslation();

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.monitoring.activeAlerts(),
    queryFn: () => monitoringApi.listActiveAlerts(),
    refetchInterval: 15_000,
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const alerts = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('monitoring.activeAlerts.title')}</h1>
        <Badge variant={alerts.length > 0 ? 'destructive' : 'default'}>
          {alerts.length} {t('monitoring.activeAlerts.count')}
        </Badge>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('monitoring.activeAlerts.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {alerts.length === 0 ? (
            <EmptyState
              title={t('monitoring.activeAlerts.empty')}
              description={t('monitoring.activeAlerts.emptyDescription')}
              icon={<AlertTriangle className="h-12 w-12" />}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('monitoring.activeAlerts.severity')}</TableHead>
                  <TableHead>{t('monitoring.activeAlerts.rule')}</TableHead>
                  <TableHead>{t('monitoring.activeAlerts.message')}</TableHead>
                  <TableHead>{t('monitoring.activeAlerts.status')}</TableHead>
                  <TableHead>{t('monitoring.activeAlerts.firedAt')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {alerts.map((alert, idx) => (
                  <TableRow key={`${alert.name}-${idx}`}>
                    <TableCell>
                      <SeverityBadge severity={alert.severity} />
                    </TableCell>
                    <TableCell className="font-medium">{alert.name}</TableCell>
                    <TableCell className="max-w-xs truncate">{alert.message}</TableCell>
                    <TableCell>
                      <Badge variant={alert.state === 'firing' ? 'destructive' : 'default'}>
                        {alert.state}
                      </Badge>
                    </TableCell>
                    <TableCell title={new Date(alert.activeAt).toLocaleString()}>
                      {alert.activeAt}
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

Component.displayName = 'ActiveAlertsPage';

function SeverityBadge({ severity }: { severity: string }) {
  const upper = severity.toUpperCase();
  const variant =
    upper === 'CRITICAL' ? 'destructive' : upper === 'WARNING' ? 'default' : 'secondary';
  return <Badge variant={variant as 'destructive' | 'default' | 'secondary'}>{severity}</Badge>;
}

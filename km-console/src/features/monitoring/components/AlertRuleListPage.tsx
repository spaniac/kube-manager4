import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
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
import { ConfirmDialog } from '@/components/shared/ConfirmDialog';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { queryKeys } from '@/lib/query/queryKeys';
import { monitoringApi } from '../api/monitoringApi';
import { AlertRuleCreateDialog } from './AlertRuleCreateDialog';
import type { AlertRule, AlertSeverity } from '../types/monitoring';

export function Component() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [deleteTarget, setDeleteTarget] = useState<AlertRule | null>(null);
  const [showCreateDialog, setShowCreateDialog] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.monitoring.alertRules(),
    queryFn: () => monitoringApi.listAlertRules(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => monitoringApi.deleteAlertRule(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.monitoring.alertRules() });
      setDeleteTarget(null);
    },
  });

  const toggleMutation = useMutation({
    mutationFn: ({ id, enabled }: { id: string; enabled: boolean }) =>
      monitoringApi.updateAlertRule(id, { enabled }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.monitoring.alertRules() });
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const rules = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('monitoring.alertRules.title')}</h1>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('monitoring.alertRules.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('monitoring.alertRules.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {rules.length === 0 ? (
            <EmptyState
              title={t('monitoring.alertRules.empty')}
              description={t('monitoring.alertRules.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('monitoring.alertRules.severity')}</TableHead>
                  <TableHead>{t('monitoring.alertRules.query')}</TableHead>
                  <TableHead>{t('monitoring.alertRules.duration')}</TableHead>
                  <TableHead>{t('monitoring.alertRules.status')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {rules.map((rule) => (
                  <TableRow key={rule.id}>
                    <TableCell className="font-medium">{rule.name}</TableCell>
                    <TableCell>
                      <SeverityBadge severity={rule.severity as AlertSeverity} />
                    </TableCell>
                    <TableCell className="font-mono text-xs max-w-xs truncate">
                      {rule.promqlExpr}
                    </TableCell>
                    <TableCell>{rule.duration}</TableCell>
                    <TableCell>
                      <button
                        type="button"
                        onClick={() =>
                          toggleMutation.mutate({
                            id: String(rule.id),
                            enabled: !rule.enabled,
                          })
                        }
                        className={`relative inline-flex h-5 w-9 items-center rounded-full transition-colors ${
                          rule.enabled ? 'bg-[hsl(var(--primary))]' : 'bg-[hsl(var(--muted))]'
                        }`}
                      >
                        <span
                          className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${
                            rule.enabled ? 'translate-x-4' : 'translate-x-0.5'
                          }`}
                        />
                      </button>
                    </TableCell>
                    <TableCell className="text-right">
                      <Button variant="ghost" size="icon" onClick={() => setDeleteTarget(rule)}>
                        <Trash2 className="h-4 w-4 text-destructive" />
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      <AlertRuleCreateDialog open={showCreateDialog} onOpenChange={setShowCreateDialog} />

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('monitoring.alertRules.deleteTitle')}
        description={t('monitoring.alertRules.deleteDescription', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'AlertRuleListPage';

function SeverityBadge({ severity }: { severity: AlertSeverity }) {
  const variantMap: Record<AlertSeverity, 'destructive' | 'default' | 'secondary'> = {
    CRITICAL: 'destructive',
    WARNING: 'default',
    INFO: 'secondary',
  };
  return <Badge variant={variantMap[severity]}>{severity}</Badge>;
}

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
import { edgeApi } from '../api/edgeApi';
import { DeviceModelCreateDialog } from './DeviceModelCreateDialog';
import type { DeviceModel } from '../types/edge';

export function Component() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<DeviceModel | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['edge', 'device-models'],
    queryFn: () => edgeApi.listDeviceModels(),
  });

  const deleteMutation = useMutation({
    mutationFn: (name: string) => edgeApi.deleteDeviceModel(name),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['edge', 'device-models'] });
      setDeleteTarget(null);
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const models = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('edge.models.title')}</h1>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('edge.models.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('edge.models.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {models.length === 0 ? (
            <EmptyState
              title={t('edge.models.empty')}
              description={t('edge.models.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('edge.models.protocol')}</TableHead>
                  <TableHead>{t('edge.models.propertyCount')}</TableHead>
                  <TableHead>{t('common.namespace')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {models.map((model) => (
                  <TableRow key={model.name}>
                    <TableCell className="font-medium">{model.name}</TableCell>
                    <TableCell>
                      <Badge variant="secondary">{model.protocol}</Badge>
                    </TableCell>
                    <TableCell>{model.properties.length}</TableCell>
                    <TableCell>{model.namespace}</TableCell>
                    <TableCell className="text-right">
                      <Button variant="ghost" size="icon" onClick={() => setDeleteTarget(model)}>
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

      <DeviceModelCreateDialog open={showCreateDialog} onOpenChange={setShowCreateDialog} />

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('edge.models.deleteTitle')}
        description={t('edge.models.deleteDescription', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.name)}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'DeviceModelListPage';

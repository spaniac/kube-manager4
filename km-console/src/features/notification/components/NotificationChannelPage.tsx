import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Plus, Trash2, Pencil, Send } from 'lucide-react';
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
import { notificationApi } from '../api/notificationApi';
import { NotificationChannelForm } from './NotificationChannelForm';
import type { NotificationChannel } from '../types/notification';

export function Component() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [deleteTarget, setDeleteTarget] = useState<NotificationChannel | null>(null);
  const [editTarget, setEditTarget] = useState<NotificationChannel | null>(null);
  const [showCreateForm, setShowCreateForm] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: queryKeys.notification.channels(),
    queryFn: () => notificationApi.listChannels(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => notificationApi.deleteChannel(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.channels() });
      setDeleteTarget(null);
    },
  });

  const testMutation = useMutation({
    mutationFn: (id: string) => notificationApi.testChannel(id),
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const channels = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('notification.channels.title')}</h1>
        <Button onClick={() => setShowCreateForm(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('notification.channels.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('notification.channels.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {channels.length === 0 ? (
            <EmptyState
              title={t('notification.channels.empty')}
              description={t('notification.channels.emptyDescription')}
              action={
                <Button onClick={() => setShowCreateForm(true)}>
                  <Plus className="mr-2 h-4 w-4" />
                  {t('notification.channels.create')}
                </Button>
              }
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('notification.channels.type')}</TableHead>
                  <TableHead>{t('notification.channels.enabled')}</TableHead>
                  <TableHead>{t('notification.channels.verified')}</TableHead>
                  <TableHead>{t('common.createdAt')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {channels.map((channel) => (
                  <TableRow key={channel.id}>
                    <TableCell className="font-medium">{channel.name}</TableCell>
                    <TableCell>
                      <Badge variant="secondary">{channel.channelType}</Badge>
                    </TableCell>
                    <TableCell>
                      <Badge variant={channel.isEnabled ? 'default' : 'secondary'}>
                        {channel.isEnabled ? t('common.yes') : t('common.no')}
                      </Badge>
                    </TableCell>
                    <TableCell>
                      <Badge variant={channel.isVerified ? 'default' : 'secondary'}>
                        {channel.isVerified ? t('common.yes') : t('common.no')}
                      </Badge>
                    </TableCell>
                    <TableCell>{new Date(channel.createdAt).toLocaleDateString()}</TableCell>
                    <TableCell className="text-right">
                      <div className="flex justify-end gap-1">
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => testMutation.mutate(String(channel.id))}
                          disabled={testMutation.isPending}
                          title={t('notification.channels.test')}
                        >
                          <Send className="h-4 w-4" />
                        </Button>
                        <Button variant="ghost" size="icon" onClick={() => setEditTarget(channel)}>
                          <Pencil className="h-4 w-4" />
                        </Button>
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => setDeleteTarget(channel)}
                        >
                          <Trash2 className="h-4 w-4 text-destructive" />
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      <NotificationChannelForm
        open={showCreateForm || !!editTarget}
        onOpenChange={(open) => {
          if (!open) {
            setShowCreateForm(false);
            setEditTarget(null);
          }
        }}
        channel={editTarget}
      />

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('notification.channels.deleteTitle')}
        description={t('notification.channels.deleteDescription', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'NotificationChannelPage';

import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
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
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
  DialogDescription,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Label } from '@/components/ui/label';
import { ConfirmDialog } from '@/components/shared/ConfirmDialog';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { queryKeys } from '@/lib/query/queryKeys';
import { notificationApi } from '../api/notificationApi';
import type { Subscription } from '../types/notification';

const EVENT_TYPES = [
  'ClusterStatusChanged',
  'AlertFired',
  'AlertResolved',
  'DeploymentFailed',
  'PodCrashLoop',
  'NodeNotReady',
  'ResourceQuotaExceeded',
];

export function Component() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [deleteTarget, setDeleteTarget] = useState<Subscription | null>(null);
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [newChannelId, setNewChannelId] = useState('');
  const [newEventPattern, setNewEventPattern] = useState('');

  const { data: subscriptions, isLoading } = useQuery({
    queryKey: queryKeys.notification.subscriptions(),
    queryFn: () => notificationApi.listSubscriptions(),
  });

  const { data: channelsData } = useQuery({
    queryKey: queryKeys.notification.channels(),
    queryFn: () => notificationApi.listChannels(),
  });

  const createMutation = useMutation({
    mutationFn: notificationApi.createSubscription,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.subscriptions() });
      setShowCreateDialog(false);
      setNewChannelId('');
      setNewEventPattern('');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => notificationApi.deleteSubscription(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.subscriptions() });
      setDeleteTarget(null);
    },
  });

  const toggleMutation = useMutation({
    mutationFn: ({ id, enabled }: { id: string; enabled: boolean }) =>
      notificationApi.updateSubscription(id, { enabled }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.subscriptions() });
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const items = subscriptions ?? [];
  const channels = channelsData?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('notification.subscriptions.title')}</h1>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('notification.subscriptions.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('notification.subscriptions.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {items.length === 0 ? (
            <EmptyState
              title={t('notification.subscriptions.empty')}
              description={t('notification.subscriptions.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('notification.subscriptions.channel')}</TableHead>
                  <TableHead>{t('notification.subscriptions.eventType')}</TableHead>
                  <TableHead>{t('notification.subscriptions.enabled')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {items.map((sub) => (
                  <TableRow key={sub.id}>
                    <TableCell className="font-medium">{sub.channelId}</TableCell>
                    <TableCell>
                      <Badge variant="secondary">{sub.eventPattern}</Badge>
                    </TableCell>
                    <TableCell>
                      <button
                        type="button"
                        onClick={() =>
                          toggleMutation.mutate({
                            id: String(sub.id),
                            enabled: !sub.enabled,
                          })
                        }
                        className={`relative inline-flex h-5 w-9 items-center rounded-full transition-colors ${
                          sub.enabled ? 'bg-[hsl(var(--primary))]' : 'bg-[hsl(var(--muted))]'
                        }`}
                      >
                        <span
                          className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${
                            sub.enabled ? 'translate-x-4' : 'translate-x-0.5'
                          }`}
                        />
                      </button>
                    </TableCell>
                    <TableCell className="text-right">
                      <Button variant="ghost" size="icon" onClick={() => setDeleteTarget(sub)}>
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

      <Dialog open={showCreateDialog} onOpenChange={setShowCreateDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{t('notification.subscriptions.create')}</DialogTitle>
            <DialogDescription>
              {t('notification.subscriptions.createDescription')}
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4">
            <div className="space-y-2">
              <Label>{t('notification.subscriptions.channel')}</Label>
              <Select value={newChannelId} onValueChange={setNewChannelId}>
                <SelectTrigger>
                  <SelectValue placeholder={t('notification.subscriptions.selectChannel')} />
                </SelectTrigger>
                <SelectContent>
                  {channels.map((ch) => (
                    <SelectItem key={ch.id} value={String(ch.id)}>
                      {ch.name} ({ch.channelType})
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label>{t('notification.subscriptions.eventType')}</Label>
              <Select value={newEventPattern} onValueChange={setNewEventPattern}>
                <SelectTrigger>
                  <SelectValue placeholder={t('notification.subscriptions.selectEvent')} />
                </SelectTrigger>
                <SelectContent>
                  {EVENT_TYPES.map((et) => (
                    <SelectItem key={et} value={et}>
                      {et}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowCreateDialog(false)}>
              {t('common.cancel')}
            </Button>
            <Button
              disabled={!newChannelId || !newEventPattern || createMutation.isPending}
              onClick={() =>
                createMutation.mutate({
                  channelId: Number(newChannelId),
                  eventPattern: newEventPattern,
                })
              }
            >
              {createMutation.isPending ? t('common.creating') : t('common.create')}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('notification.subscriptions.deleteTitle')}
        description={t('notification.subscriptions.deleteDescription')}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'NotificationSubscriptionPage';

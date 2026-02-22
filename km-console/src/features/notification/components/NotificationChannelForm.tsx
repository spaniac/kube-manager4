import { useEffect } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
  DialogDescription,
} from '@/components/ui/dialog';
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { queryKeys } from '@/lib/query/queryKeys';
import { notificationApi } from '../api/notificationApi';
import type { ChannelType, NotificationChannel } from '../types/notification';

const schema = z.object({
  name: z.string().min(1).max(100),
  channelType: z.enum(['EMAIL', 'SLACK', 'WEBHOOK', 'TELEGRAM']),
  // Dynamic config fields
  smtpHost: z.string().optional(),
  smtpPort: z.coerce.number().optional(),
  from: z.string().optional(),
  emailUsername: z.string().optional(),
  emailPassword: z.string().optional(),
  webhookUrl: z.string().optional(),
  url: z.string().optional(),
  botToken: z.string().optional(),
  chatId: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

type NotificationChannelFormProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  channel?: NotificationChannel | null;
};

export function NotificationChannelForm({
  open,
  onOpenChange,
  channel,
}: NotificationChannelFormProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const isEdit = !!channel;

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: '',
      channelType: 'SLACK',
    },
  });

  useEffect(() => {
    if (channel) {
      form.reset({
        name: channel.name,
        channelType: channel.channelType,
      });
    } else {
      form.reset({
        name: '',
        channelType: 'SLACK',
      });
    }
  }, [channel, form]);

  const createMutation = useMutation({
    mutationFn: notificationApi.createChannel,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.channels() });
      onOpenChange(false);
    },
  });

  const updateMutation = useMutation({
    mutationFn: (data: { id: string; config: Record<string, unknown>; name: string }) =>
      notificationApi.updateChannel(data.id, { name: data.name, config: data.config }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.channels() });
      onOpenChange(false);
    },
  });

  const channelType = form.watch('channelType');

  const buildConfig = (values: FormValues): Record<string, unknown> => {
    switch (values.channelType) {
      case 'EMAIL':
        return {
          smtpHost: values.smtpHost,
          smtpPort: values.smtpPort,
          from: values.from,
          username: values.emailUsername,
          password: values.emailPassword,
        };
      case 'SLACK':
        return { webhookUrl: values.webhookUrl };
      case 'WEBHOOK':
        return { url: values.url };
      case 'TELEGRAM':
        return { botToken: values.botToken, chatId: values.chatId };
      default:
        return {};
    }
  };

  const onSubmit = (values: FormValues) => {
    const config = buildConfig(values);
    if (isEdit && channel) {
      updateMutation.mutate({ id: String(channel.id), name: values.name, config });
    } else {
      createMutation.mutate({
        name: values.name,
        channelType: values.channelType as ChannelType,
        config,
      });
    }
  };

  const isPending = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {isEdit ? t('notification.channels.edit') : t('notification.channels.create')}
          </DialogTitle>
          <DialogDescription>
            {isEdit
              ? t('notification.channels.editDescription')
              : t('notification.channels.createDescription')}
          </DialogDescription>
        </DialogHeader>
        <Form {...form}>
          <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
            <FormField
              control={form.control}
              name="name"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>{t('common.name')}</FormLabel>
                  <FormControl>
                    <Input placeholder={t('notification.channels.namePlaceholder')} {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="channelType"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>{t('notification.channels.type')}</FormLabel>
                  <Select onValueChange={field.onChange} value={field.value} disabled={isEdit}>
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      <SelectItem value="EMAIL">Email</SelectItem>
                      <SelectItem value="SLACK">Slack</SelectItem>
                      <SelectItem value="WEBHOOK">Webhook</SelectItem>
                      <SelectItem value="TELEGRAM">Telegram</SelectItem>
                    </SelectContent>
                  </Select>
                  <FormMessage />
                </FormItem>
              )}
            />

            {channelType === 'EMAIL' && (
              <>
                <FormField
                  control={form.control}
                  name="smtpHost"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>{t('notification.channels.smtpHost')}</FormLabel>
                      <FormControl>
                        <Input placeholder="smtp.example.com" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
                <FormField
                  control={form.control}
                  name="smtpPort"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>{t('notification.channels.smtpPort')}</FormLabel>
                      <FormControl>
                        <Input type="number" placeholder="587" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
                <FormField
                  control={form.control}
                  name="from"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>{t('notification.channels.from')}</FormLabel>
                      <FormControl>
                        <Input placeholder="noreply@example.com" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
                <FormField
                  control={form.control}
                  name="emailUsername"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>{t('notification.channels.username')}</FormLabel>
                      <FormControl>
                        <Input {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
                <FormField
                  control={form.control}
                  name="emailPassword"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>{t('notification.channels.password')}</FormLabel>
                      <FormControl>
                        <Input type="password" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </>
            )}

            {channelType === 'SLACK' && (
              <FormField
                control={form.control}
                name="webhookUrl"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>{t('notification.channels.webhookUrl')}</FormLabel>
                    <FormControl>
                      <Input placeholder="https://hooks.slack.com/services/..." {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            )}

            {channelType === 'WEBHOOK' && (
              <FormField
                control={form.control}
                name="url"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>URL</FormLabel>
                    <FormControl>
                      <Input placeholder="https://example.com/webhook" {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            )}

            {channelType === 'TELEGRAM' && (
              <>
                <FormField
                  control={form.control}
                  name="botToken"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>{t('notification.channels.botToken')}</FormLabel>
                      <FormControl>
                        <Input type="password" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
                <FormField
                  control={form.control}
                  name="chatId"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>{t('notification.channels.chatId')}</FormLabel>
                      <FormControl>
                        <Input {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </>
            )}

            <DialogFooter>
              <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                {t('common.cancel')}
              </Button>
              <Button type="submit" disabled={isPending}>
                {isPending ? t('common.saving') : t('common.save')}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  );
}

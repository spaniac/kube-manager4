import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { Check, CheckCheck, ExternalLink } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { ScrollArea } from '@/components/ui/scroll-area';
import { Separator } from '@/components/ui/separator';
import { queryKeys } from '@/lib/query/queryKeys';
import { notificationApi } from '../api/notificationApi';
import { formatAge } from '@/lib/utils/format';
import type { InAppNotification } from '../types/notification';

type NotificationDropdownProps = {
  onClose: () => void;
};

export function NotificationDropdown({ onClose }: NotificationDropdownProps) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data } = useQuery({
    queryKey: queryKeys.notification.myNotifications(),
    queryFn: () => notificationApi.listMyNotifications({ size: 20 }),
  });

  const markReadMutation = useMutation({
    mutationFn: (id: string) => notificationApi.markAsRead(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.myNotifications() });
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.unreadCount() });
    },
  });

  const markAllReadMutation = useMutation({
    mutationFn: () => notificationApi.markAllAsRead(),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.myNotifications() });
      queryClient.invalidateQueries({ queryKey: queryKeys.notification.unreadCount() });
    },
  });

  const notifications = data?.items ?? [];

  const handleClick = (notification: InAppNotification) => {
    if (!notification.read) {
      markReadMutation.mutate(String(notification.id));
    }
    if (notification.link) {
      navigate(notification.link);
      onClose();
    }
  };

  return (
    <div className="absolute right-0 top-full z-50 mt-1 w-80 rounded-md border border-[hsl(var(--border))] bg-[hsl(var(--card))] shadow-lg">
      <div className="flex items-center justify-between p-3">
        <h3 className="text-sm font-semibold">{t('notification.bell.title')}</h3>
        <Button
          variant="ghost"
          size="sm"
          onClick={() => markAllReadMutation.mutate()}
          disabled={markAllReadMutation.isPending}
          className="h-7 text-xs"
        >
          <CheckCheck className="mr-1 h-3 w-3" />
          {t('notification.bell.markAllRead')}
        </Button>
      </div>
      <Separator />
      <ScrollArea className="max-h-[400px]">
        {notifications.length === 0 ? (
          <p className="p-6 text-center text-sm text-[hsl(var(--muted-foreground))]">
            {t('notification.bell.empty')}
          </p>
        ) : (
          <div>
            {notifications.map((notification) => (
              <button
                key={notification.id}
                type="button"
                className={`flex w-full gap-3 p-3 text-left transition-colors hover:bg-[hsl(var(--accent))] ${
                  !notification.read ? 'bg-[hsl(var(--accent))]/50' : ''
                }`}
                onClick={() => handleClick(notification)}
              >
                <div className="flex-1 space-y-1">
                  <div className="flex items-center gap-2">
                    <SeverityDot severity={notification.severity} />
                    <p className="text-sm font-medium leading-tight">{notification.title}</p>
                  </div>
                  <p className="text-xs text-[hsl(var(--muted-foreground))] line-clamp-2">
                    {notification.message}
                  </p>
                  <div className="flex items-center gap-2">
                    <span className="text-xs text-[hsl(var(--muted-foreground))]">
                      {formatAge(notification.createdAt)}
                    </span>
                    {notification.link && (
                      <ExternalLink className="h-3 w-3 text-[hsl(var(--muted-foreground))]" />
                    )}
                  </div>
                </div>
                {!notification.read && (
                  <button
                    type="button"
                    onClick={(e) => {
                      e.stopPropagation();
                      markReadMutation.mutate(String(notification.id));
                    }}
                    className="self-start p-1 text-[hsl(var(--muted-foreground))] hover:text-[hsl(var(--foreground))]"
                    title={t('notification.bell.markRead')}
                  >
                    <Check className="h-3 w-3" />
                  </button>
                )}
              </button>
            ))}
          </div>
        )}
      </ScrollArea>
      <Separator />
      <div className="p-2">
        <Button
          variant="ghost"
          size="sm"
          className="w-full text-xs"
          onClick={() => {
            navigate('/notifications/subscriptions');
            onClose();
          }}
        >
          {t('notification.bell.viewSettings')}
        </Button>
      </div>
    </div>
  );
}

function SeverityDot({ severity }: { severity: InAppNotification['severity'] }) {
  const colorMap: Record<InAppNotification['severity'], string> = {
    CRITICAL: 'bg-[hsl(0,84%,60%)]',
    WARNING: 'bg-[hsl(38,92%,50%)]',
    INFO: 'bg-[hsl(220,70%,50%)]',
  };
  return <span className={`inline-block h-2 w-2 rounded-full ${colorMap[severity]}`} />;
}

import { useState, useEffect, useCallback, useRef } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Bell } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { queryKeys } from '@/lib/query/queryKeys';
import { notificationApi } from '../api/notificationApi';
import { NotificationDropdown } from './NotificationDropdown';
import type { SSENotificationEvent } from '../types/notification';

export function NotificationBell() {
  const queryClient = useQueryClient();
  const [showDropdown, setShowDropdown] = useState(false);
  const bellRef = useRef<HTMLDivElement>(null);

  const { data: unreadData } = useQuery({
    queryKey: queryKeys.notification.unreadCount(),
    queryFn: () => notificationApi.getUnreadCount(),
    refetchInterval: 60_000,
  });

  const unreadCount = unreadData?.unreadCount ?? 0;

  const handleSSEMessage = useCallback(
    (event: MessageEvent) => {
      try {
        const data = JSON.parse(event.data as string) as
          | SSENotificationEvent
          | { unreadCount: number };
        if ('unreadCount' in data) {
          queryClient.setQueryData(queryKeys.notification.unreadCount(), {
            unreadCount: data.unreadCount,
          });
        } else {
          queryClient.invalidateQueries({ queryKey: queryKeys.notification.myNotifications() });
          queryClient.invalidateQueries({ queryKey: queryKeys.notification.unreadCount() });
        }
      } catch {
        // ignore parse errors
      }
    },
    [queryClient],
  );

  useEffect(() => {
    const url = notificationApi.getStreamUrl();
    const eventSource = new EventSource(url);

    eventSource.addEventListener('notification', handleSSEMessage);
    eventSource.addEventListener('badge', handleSSEMessage);

    eventSource.onerror = () => {
      eventSource.close();
      // Auto-reconnect after 5s
      const timer = setTimeout(() => {
        // Re-trigger by invalidating
        queryClient.invalidateQueries({ queryKey: queryKeys.notification.unreadCount() });
      }, 5000);
      return () => clearTimeout(timer);
    };

    return () => {
      eventSource.close();
    };
  }, [handleSSEMessage, queryClient]);

  // Close dropdown when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (bellRef.current && !bellRef.current.contains(event.target as Node)) {
        setShowDropdown(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  return (
    <div ref={bellRef} className="relative">
      <Button
        variant="ghost"
        size="icon"
        onClick={() => setShowDropdown((prev) => !prev)}
        className="relative"
      >
        <Bell className="h-4 w-4" />
        {unreadCount > 0 && (
          <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-[hsl(var(--destructive))] px-1 text-[10px] font-bold text-[hsl(var(--destructive-foreground))]">
            {unreadCount > 99 ? '99+' : unreadCount}
          </span>
        )}
      </Button>

      {showDropdown && <NotificationDropdown onClose={() => setShowDropdown(false)} />}
    </div>
  );
}

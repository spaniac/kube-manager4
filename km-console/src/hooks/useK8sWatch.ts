import { useEffect, useRef, useCallback } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { useClusterStore } from '@/stores/clusterStore';

type WatchEvent<T> = {
  type: 'ADDED' | 'MODIFIED' | 'DELETED';
  object: T;
};

type UseK8sWatchOptions<T> = {
  kind: string;
  namespace?: string;
  labelSelector?: string;
  enabled?: boolean;
  onEvent?: (event: WatchEvent<T>) => void;
};

export function useK8sWatch<T extends { metadata: { name: string; uid: string } }>({
  kind,
  namespace,
  labelSelector,
  enabled = true,
  onEvent,
}: UseK8sWatchOptions<T>) {
  const queryClient = useQueryClient();
  const clusterId = useClusterStore((s) => s.currentClusterId);
  const eventSourceRef = useRef<EventSource | null>(null);
  const reconnectTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  const connect = useCallback(() => {
    if (!clusterId || !enabled) return;

    const params = new URLSearchParams();
    if (namespace) params.set('namespace', namespace);
    if (labelSelector) params.set('labelSelector', labelSelector);
    const token = localStorage.getItem('km-access-token');
    if (token) params.set('token', token);

    const url = `/api/v1/clusters/${clusterId}/watch/${kind}?${params.toString()}`;
    const es = new EventSource(url);
    eventSourceRef.current = es;

    function handleEvent(event: MessageEvent) {
      const watchEvent = JSON.parse(event.data as string) as WatchEvent<T>;

      const listKey = queryKeys.resources.list(clusterId!, kind, namespace ?? '');
      queryClient.setQueryData(listKey, (old: { items: T[] } | undefined) => {
        if (!old) return old;
        return updateResourceList(old, watchEvent);
      });

      onEvent?.(watchEvent);
    }

    es.addEventListener('ADDED', handleEvent);
    es.addEventListener('MODIFIED', handleEvent);
    es.addEventListener('DELETED', handleEvent);

    es.onerror = () => {
      es.close();
      reconnectTimerRef.current = setTimeout(() => {
        connect();
      }, 3000);
    };
  }, [clusterId, kind, namespace, labelSelector, enabled, queryClient, onEvent]);

  useEffect(() => {
    connect();
    return () => {
      if (reconnectTimerRef.current) {
        clearTimeout(reconnectTimerRef.current);
      }
      eventSourceRef.current?.close();
    };
  }, [connect]);
}

function updateResourceList<T extends { metadata: { name: string; uid: string } }>(
  current: { items: T[] },
  event: WatchEvent<T>,
): { items: T[] } {
  switch (event.type) {
    case 'ADDED':
      return { ...current, items: [...current.items, event.object] };
    case 'MODIFIED':
      return {
        ...current,
        items: current.items.map((item) =>
          item.metadata.uid === event.object.metadata.uid ? event.object : item,
        ),
      };
    case 'DELETED':
      return {
        ...current,
        items: current.items.filter((item) => item.metadata.uid !== event.object.metadata.uid),
      };
  }
}

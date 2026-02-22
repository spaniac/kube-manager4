import { useRef, useCallback, useEffect } from 'react';
import type { Terminal } from '@xterm/xterm';

type UseK8sExecOptions = {
  clusterId: string;
  namespace: string;
  podName: string;
  containerName: string;
  shell?: string;
  onConnect?: () => void;
  onDisconnect?: () => void;
  onError?: (error: Event) => void;
};

export function useK8sExec({
  clusterId,
  namespace,
  podName,
  containerName,
  shell = '/bin/sh',
  onConnect,
  onDisconnect,
  onError,
}: UseK8sExecOptions) {
  const wsRef = useRef<WebSocket | null>(null);

  const connect = useCallback(
    (terminal: Terminal) => {
      const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
      const wsHost = window.location.host;
      const params = new URLSearchParams({ container: containerName, shell });
      const token = localStorage.getItem('km-access-token');
      if (token) params.set('token', token);
      const url = `${wsProtocol}//${wsHost}/api/v1/clusters/${clusterId}/k8s/namespaces/${namespace}/pods/${podName}/exec?${params.toString()}`;

      const ws = new WebSocket(url);
      wsRef.current = ws;

      ws.onopen = () => {
        onConnect?.();
        ws.send(
          JSON.stringify({
            type: 'resize',
            cols: terminal.cols,
            rows: terminal.rows,
          }),
        );
      };

      ws.onmessage = (event) => {
        const data = JSON.parse(event.data as string) as {
          type: string;
          data?: string;
          code?: number;
        };
        if (data.type === 'stdout' || data.type === 'stderr') {
          terminal.write(data.data ?? '');
        }
      };

      ws.onclose = () => onDisconnect?.();
      ws.onerror = (event) => onError?.(event);

      terminal.onData((inputData) => {
        if (ws.readyState === WebSocket.OPEN) {
          ws.send(JSON.stringify({ type: 'stdin', data: inputData }));
        }
      });

      terminal.onResize(({ cols, rows }) => {
        if (ws.readyState === WebSocket.OPEN) {
          ws.send(JSON.stringify({ type: 'resize', cols, rows }));
        }
      });
    },
    [clusterId, namespace, podName, containerName, shell, onConnect, onDisconnect, onError],
  );

  const disconnect = useCallback(() => {
    wsRef.current?.close();
    wsRef.current = null;
  }, []);

  useEffect(() => {
    return () => {
      disconnect();
    };
  }, [disconnect]);

  return { connect, disconnect };
}

import { useEffect, useRef, useState } from 'react';
import { Button } from '@/components/ui/button';
import { SSEClient } from '@/lib/api/sse';

type LogViewerProps = {
  clusterId: string;
  namespace: string;
  podName: string;
  containerName: string;
};

export function LogViewer({ clusterId, namespace, podName, containerName }: LogViewerProps) {
  const [logs, setLogs] = useState<string[]>([]);
  const [isStreaming, setIsStreaming] = useState(false);
  const logContainerRef = useRef<HTMLDivElement>(null);
  const sseClientRef = useRef<SSEClient | null>(null);
  const [autoScroll, setAutoScroll] = useState(true);

  useEffect(() => {
    if (autoScroll && logContainerRef.current) {
      logContainerRef.current.scrollTop = logContainerRef.current.scrollHeight;
    }
  }, [logs, autoScroll]);

  function startStreaming() {
    const params = new URLSearchParams({ container: containerName, tailLines: '100' });
    const url = `/api/v1/clusters/${clusterId}/k8s/namespaces/${namespace}/pods/${podName}/logs/stream?${params.toString()}`;

    const client = new SSEClient({
      url,
      eventTypes: ['log'],
      onMessage: (event) => {
        const data = JSON.parse(event.data) as { message: string };
        setLogs((prev) => [...prev, data.message]);
      },
      onOpen: () => setIsStreaming(true),
      onError: () => setIsStreaming(false),
    });

    client.connect();
    sseClientRef.current = client;
  }

  function stopStreaming() {
    sseClientRef.current?.disconnect();
    sseClientRef.current = null;
    setIsStreaming(false);
  }

  useEffect(() => {
    return () => {
      sseClientRef.current?.disconnect();
    };
  }, []);

  return (
    <div className="flex flex-col gap-2">
      <div className="flex items-center gap-2">
        {isStreaming ? (
          <Button variant="outline" size="sm" onClick={stopStreaming}>
            스트리밍 중지
          </Button>
        ) : (
          <Button variant="outline" size="sm" onClick={startStreaming}>
            로그 스트리밍
          </Button>
        )}
        <Button
          variant="ghost"
          size="sm"
          onClick={() => setAutoScroll(!autoScroll)}
        >
          자동 스크롤: {autoScroll ? 'ON' : 'OFF'}
        </Button>
        <Button variant="ghost" size="sm" onClick={() => setLogs([])}>
          초기화
        </Button>
      </div>
      <div
        ref={logContainerRef}
        className="h-[400px] overflow-auto rounded-md bg-zinc-950 p-4 font-mono text-xs text-zinc-300"
      >
        {logs.length === 0 ? (
          <p className="text-zinc-500">로그가 없습니다. 스트리밍을 시작하세요.</p>
        ) : (
          logs.map((line, i) => (
            <div key={i} className="whitespace-pre-wrap">
              {line}
            </div>
          ))
        )}
      </div>
    </div>
  );
}

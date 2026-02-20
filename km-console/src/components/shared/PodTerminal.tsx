import { useEffect, useRef } from 'react';
import { useK8sExec } from '@/hooks/useK8sExec';

type PodTerminalProps = {
  clusterId: string;
  namespace: string;
  podName: string;
  containerName: string;
};

export function PodTerminal({ clusterId, namespace, podName, containerName }: PodTerminalProps) {
  const terminalRef = useRef<HTMLDivElement>(null);
  const initializedRef = useRef(false);
  const { connect, disconnect } = useK8sExec({
    clusterId,
    namespace,
    podName,
    containerName,
  });

  useEffect(() => {
    if (initializedRef.current || !terminalRef.current) return;
    initializedRef.current = true;

    let cleanup: (() => void) | undefined;

    void (async () => {
      const { Terminal } = await import('@xterm/xterm');
      const { FitAddon } = await import('@xterm/addon-fit');
      await import('@xterm/xterm/css/xterm.css');

      const terminal = new Terminal({
        cursorBlink: true,
        fontSize: 13,
        fontFamily: 'Menlo, Monaco, "Courier New", monospace',
        theme: {
          background: '#1a1b26',
          foreground: '#a9b1d6',
        },
      });

      const fitAddon = new FitAddon();
      terminal.loadAddon(fitAddon);

      if (terminalRef.current) {
        terminal.open(terminalRef.current);
        fitAddon.fit();
        connect(terminal);
      }

      const observer = new ResizeObserver(() => {
        fitAddon.fit();
      });
      if (terminalRef.current) {
        observer.observe(terminalRef.current);
      }

      cleanup = () => {
        observer.disconnect();
        terminal.dispose();
        disconnect();
      };
    })();

    return () => {
      cleanup?.();
    };
  }, [connect, disconnect]);

  return <div ref={terminalRef} className="h-full w-full min-h-[300px]" />;
}

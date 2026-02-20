type SSEOptions = {
  url: string;
  onMessage?: (event: MessageEvent) => void;
  onError?: (event: Event) => void;
  onOpen?: (event: Event) => void;
  eventTypes?: string[];
  reconnectDelay?: number;
};

export class SSEClient {
  private eventSource: EventSource | null = null;
  private reconnectTimer: ReturnType<typeof setTimeout> | null = null;
  private options: SSEOptions;
  private shouldReconnect = true;

  constructor(options: SSEOptions) {
    this.options = options;
  }

  connect(): void {
    if (this.eventSource) {
      this.eventSource.close();
    }

    const token = localStorage.getItem('km-access-token');
    const separator = this.options.url.includes('?') ? '&' : '?';
    const url = token
      ? `${this.options.url}${separator}token=${encodeURIComponent(token)}`
      : this.options.url;

    this.eventSource = new EventSource(url);

    this.eventSource.onopen = (event) => {
      this.options.onOpen?.(event);
    };

    this.eventSource.onerror = (event) => {
      this.options.onError?.(event);
      this.eventSource?.close();
      if (this.shouldReconnect) {
        this.reconnectTimer = setTimeout(() => {
          this.connect();
        }, this.options.reconnectDelay ?? 3000);
      }
    };

    if (this.options.eventTypes) {
      for (const eventType of this.options.eventTypes) {
        this.eventSource.addEventListener(eventType, (event) => {
          this.options.onMessage?.(event as MessageEvent);
        });
      }
    } else {
      this.eventSource.onmessage = (event) => {
        this.options.onMessage?.(event);
      };
    }
  }

  disconnect(): void {
    this.shouldReconnect = false;
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
    this.eventSource?.close();
    this.eventSource = null;
  }
}

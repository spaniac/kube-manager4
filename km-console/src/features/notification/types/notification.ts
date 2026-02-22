export type ChannelType = 'EMAIL' | 'SLACK' | 'WEBHOOK' | 'TELEGRAM';

export type EmailConfig = {
  smtpHost: string;
  smtpPort: number;
  from: string;
  username: string;
  password: string;
};

export type SlackConfig = {
  webhookUrl: string;
};

export type WebhookConfig = {
  url: string;
  headers?: Record<string, string>;
};

export type TelegramConfig = {
  botToken: string;
  chatId: string;
};

export type ChannelConfig = EmailConfig | SlackConfig | WebhookConfig | TelegramConfig;

export type NotificationChannel = {
  id: number;
  name: string;
  channelType: ChannelType;
  isEnabled: boolean;
  isVerified: boolean;
  createdAt: string;
  updatedAt: string;
};

export type CreateChannelRequest = {
  name: string;
  channelType: ChannelType;
  config: Record<string, unknown>;
};

export type UpdateChannelRequest = {
  name?: string;
  config?: Record<string, unknown>;
  isEnabled?: boolean;
};

export type Subscription = {
  id: number;
  userId: number;
  channelId: number;
  eventPattern: string;
  enabled: boolean;
  createdAt: string;
  updatedAt: string;
};

export type CreateSubscriptionRequest = {
  channelId: number;
  eventPattern: string;
};

export type UpdateSubscriptionRequest = {
  eventPattern?: string;
  enabled?: boolean;
};

export type InAppNotification = {
  id: number;
  userId: number;
  title: string;
  message: string;
  severity: 'CRITICAL' | 'WARNING' | 'INFO';
  eventType: string;
  link?: string;
  read: boolean;
  createdAt: string;
};

export type UnreadCount = {
  unreadCount: number;
};

export type SSENotificationEvent = {
  id: number;
  title: string;
  message: string;
  severity: 'CRITICAL' | 'WARNING' | 'INFO';
  eventType: string;
  link?: string;
  createdAt: string;
};

export type SSEBadgeEvent = {
  unreadCount: number;
};

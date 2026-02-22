import { useTranslation } from 'react-i18next';
import { Badge } from '@/components/ui/badge';
import { cn } from '@/lib/utils/cn';

const STATUS_KEYS: Record<string, string> = {
  Running: 'status.running',
  Succeeded: 'status.succeeded',
  Completed: 'status.completed',
  Available: 'status.available',
  Connected: 'status.connected',
  Ready: 'status.ready',
  CONNECTED: 'status.connected',
  ACTIVE: 'status.active',
  Bound: 'status.bound',
  Pending: 'status.pending',
  ContainerCreating: 'status.containerCreating',
  PENDING: 'status.pending',
  Progressing: 'status.progressing',
  Failed: 'status.failed',
  Error: 'status.error',
  CrashLoopBackOff: 'status.crashLoopBackOff',
  ImagePullBackOff: 'status.imagePullBackOff',
  Unavailable: 'status.unavailable',
  Disconnected: 'status.disconnected',
  DISCONNECTED: 'status.disconnected',
  NotReady: 'status.notReady',
  Lost: 'status.lost',
  Terminating: 'status.terminating',
  Degraded: 'status.degraded',
  DEGRADED: 'status.degraded',
  Unknown: 'status.unknown',
  SYNCED: 'status.synced',
  SYNCING: 'status.syncing',
  FAILED: 'status.failed',
  RUNNING: 'status.running',
  SUCCESS: 'status.success',
  CANCELLED: 'status.cancelled',
  SUSPENDED: 'status.suspended',
  DELETED: 'status.deleted',
};

const STATUS_VARIANTS: Record<string, string> = {
  Running: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Succeeded: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Completed: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Available: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Connected: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Ready: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  CONNECTED: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  ACTIVE: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
  Bound: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',

  Pending: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
  ContainerCreating: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
  PENDING: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
  Progressing: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',

  Failed: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  Error: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  CrashLoopBackOff: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  ImagePullBackOff: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  Unavailable: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  Disconnected: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  DISCONNECTED: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  NotReady: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
  Lost: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',

  Terminating: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400',
  Degraded: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400',
  DEGRADED: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400',

  Unknown: 'bg-gray-100 text-gray-800 dark:bg-gray-900/30 dark:text-gray-400',
};

type StatusBadgeProps = {
  status: string;
  className?: string;
};

export function StatusBadge({ status, className }: StatusBadgeProps) {
  const { t } = useTranslation();
  const variant = STATUS_VARIANTS[status] ?? STATUS_VARIANTS['Unknown']!;
  return (
    <Badge className={cn('border-transparent font-medium', variant, className)}>{t(STATUS_KEYS[status] ?? 'status.unknown')}</Badge>
  );
}

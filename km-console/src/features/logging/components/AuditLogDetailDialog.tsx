import { useTranslation } from 'react-i18next';
import { Badge } from '@/components/ui/badge';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
} from '@/components/ui/dialog';
import { Separator } from '@/components/ui/separator';
import type { AuditLog } from '../types/logging';

type AuditLogDetailDialogProps = {
  log: AuditLog | null;
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function AuditLogDetailDialog({ log, open, onOpenChange }: AuditLogDetailDialogProps) {
  const { t } = useTranslation();

  if (!log) return null;

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>{t('auditLog.detail.title')}</DialogTitle>
          <DialogDescription>{t('auditLog.traceId')}: {log.traceId}</DialogDescription>
        </DialogHeader>

        <div className="space-y-4">
          <div className="grid grid-cols-2 gap-3">
            <DetailItem label={t('auditLog.username')} value={log.username} />
            <DetailItem label={t('auditLog.action')}>
              <Badge variant={log.action === 'DELETE' ? 'destructive' : 'default'}>
                {log.action}
              </Badge>
            </DetailItem>
            <DetailItem label={t('auditLog.resourceType')} value={log.resourceType} />
            <DetailItem label={t('auditLog.resourceName')} value={log.resourceName} mono />
            <DetailItem label={t('auditLog.cluster')} value={log.clusterName ?? '-'} />
            <DetailItem label={t('auditLog.namespace')} value={log.namespace ?? '-'} />
            <DetailItem label={t('auditLog.responseCode')}>
              <Badge variant={log.responseCode < 400 ? 'default' : 'destructive'}>
                {log.responseCode}
              </Badge>
            </DetailItem>
            <DetailItem label={t('auditLog.ipAddress')} value={log.ipAddress} mono />
          </div>

          <DetailItem label={t('auditLog.time')} value={new Date(log.createdAt).toLocaleString()} />

          {log.requestBody && (
            <>
              <Separator />
              <div className="space-y-1">
                <p className="text-sm font-medium text-[hsl(var(--muted-foreground))]">
                  {t('auditLog.detail.requestBody')}
                </p>
                <pre className="max-h-48 overflow-auto rounded-md bg-[hsl(var(--muted))] p-3 text-xs">
                  {formatJson(log.requestBody)}
                </pre>
              </div>
            </>
          )}
        </div>
      </DialogContent>
    </Dialog>
  );
}

function DetailItem({
  label,
  value,
  mono,
  children,
}: {
  label: string;
  value?: string;
  mono?: boolean;
  children?: React.ReactNode;
}) {
  return (
    <div className="space-y-0.5">
      <p className="text-xs text-[hsl(var(--muted-foreground))]">{label}</p>
      {children ?? <p className={`text-sm font-medium ${mono ? 'font-mono' : ''}`}>{value}</p>}
    </div>
  );
}

function formatJson(text: string): string {
  try {
    return JSON.stringify(JSON.parse(text), null, 2);
  } catch {
    return text;
  }
}

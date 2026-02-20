import { Inbox } from 'lucide-react';
import type { ReactNode } from 'react';

type EmptyStateProps = {
  title: string;
  description?: string;
  icon?: ReactNode;
  action?: ReactNode;
};

export function EmptyState({ title, description, icon, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center gap-4 py-16">
      <div className="text-[hsl(var(--muted-foreground))]">
        {icon ?? <Inbox className="h-12 w-12" />}
      </div>
      <div className="text-center">
        <h3 className="text-lg font-semibold">{title}</h3>
        {description && (
          <p className="mt-1 text-sm text-[hsl(var(--muted-foreground))]">{description}</p>
        )}
      </div>
      {action && <div>{action}</div>}
    </div>
  );
}

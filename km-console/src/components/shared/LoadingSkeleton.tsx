import { Skeleton } from '@/components/ui/skeleton';

type LoadingSkeletonProps = {
  type: 'table' | 'card-grid' | 'detail' | 'chart';
  count?: number;
};

export function LoadingSkeleton({ type, count = 5 }: LoadingSkeletonProps) {
  switch (type) {
    case 'table':
      return (
        <div className="space-y-3">
          <Skeleton className="h-10 w-full" />
          {Array.from({ length: count }).map((_, i) => (
            <Skeleton key={i} className="h-12 w-full" />
          ))}
        </div>
      );
    case 'card-grid':
      return (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: count }).map((_, i) => (
            <Skeleton key={i} className="h-32 w-full rounded-lg" />
          ))}
        </div>
      );
    case 'detail':
      return (
        <div className="space-y-4">
          <Skeleton className="h-8 w-1/3" />
          <Skeleton className="h-4 w-2/3" />
          <Skeleton className="h-64 w-full" />
        </div>
      );
    case 'chart':
      return <Skeleton className="h-64 w-full rounded-lg" />;
  }
}

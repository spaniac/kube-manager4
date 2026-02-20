import { Link } from 'react-router-dom';
import { Button } from '@/components/ui/button';

export function Component() {
  return (
    <div className="flex h-screen flex-col items-center justify-center gap-4">
      <h1 className="text-6xl font-bold text-[hsl(var(--muted-foreground))]">404</h1>
      <p className="text-xl">페이지를 찾을 수 없습니다.</p>
      <Button asChild>
        <Link to="/">홈으로 이동</Link>
      </Button>
    </div>
  );
}

Component.displayName = 'NotFoundPage';

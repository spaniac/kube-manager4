import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { Button } from '@/components/ui/button';

export function Component() {
  const { t } = useTranslation();
  return (
    <div className="flex h-screen flex-col items-center justify-center gap-4">
      <h1 className="text-6xl font-bold text-[hsl(var(--muted-foreground))]">404</h1>
      <p className="text-xl">{t('error.pageNotFound')}</p>
      <Button asChild>
        <Link to="/">{t('error.goHome')}</Link>
      </Button>
    </div>
  );
}

Component.displayName = 'NotFoundPage';

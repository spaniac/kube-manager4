import { useTranslation } from 'react-i18next';
import { Badge } from '@/components/ui/badge';
import type { AppCategory } from '../types/appstore';

type AppCategoryBadgeProps = {
  category: AppCategory;
};

const CATEGORY_KEYS: Record<string, string> = {
  DATABASE: 'appstore.category.database',
  MESSAGING: 'appstore.category.messaging',
  MONITORING: 'appstore.category.monitoring',
  NETWORKING: 'appstore.category.networking',
  STORAGE: 'appstore.category.storage',
  SECURITY: 'appstore.category.security',
  CI_CD: 'appstore.category.ciCd',
  OTHER: 'appstore.category.other',
};

export function AppCategoryBadge({ category }: AppCategoryBadgeProps) {
  const { t } = useTranslation();
  return <Badge variant="outline">{t(CATEGORY_KEYS[category] ?? 'appstore.category.other')}</Badge>;
}

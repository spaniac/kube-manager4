import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Search } from 'lucide-react';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { appstoreApi } from '../api/appstoreApi';
import { AppCategoryBadge } from './AppCategoryBadge';
import type { AppCategory } from '../types/appstore';

const ALL_CATEGORIES: AppCategory[] = [
  'DATABASE',
  'MESSAGING',
  'MONITORING',
  'NETWORKING',
  'STORAGE',
  'SECURITY',
  'CI_CD',
  'OTHER',
];

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState<string>('ALL');

  const { data, isLoading } = useQuery({
    queryKey: ['appstore', 'catalog', search, category],
    queryFn: () =>
      appstoreApi.listCatalog({
        search: search || undefined,
        category: category !== 'ALL' ? (category as AppCategory) : undefined,
      }),
  });

  if (isLoading) return <LoadingSkeleton type="card-grid" count={6} />;

  const apps = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('appstore.catalog.title')}</h1>
      </div>

      <div className="flex items-center gap-4">
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[hsl(var(--muted-foreground))]" />
          <Input
            placeholder={t('common.search')}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={category} onValueChange={setCategory}>
          <SelectTrigger className="w-[180px]">
            <SelectValue placeholder={t('appstore.catalog.allCategories')} />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="ALL">{t('appstore.catalog.allCategories')}</SelectItem>
            {ALL_CATEGORIES.map((cat) => (
              <SelectItem key={cat} value={cat}>
                {cat}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>

      {apps.length === 0 ? (
        <EmptyState
          title={t('appstore.catalog.empty')}
          description={t('appstore.catalog.emptyDescription')}
        />
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
          {apps.map((app) => (
            <Card
              key={app.id}
              className="cursor-pointer transition-shadow hover:shadow-md"
              onClick={() => navigate(`/appstore/catalog/${app.id}`)}
            >
              <CardHeader className="pb-3">
                <div className="flex items-start justify-between">
                  <div className="flex items-center gap-3">
                    {app.iconUrl ? (
                      <img src={app.iconUrl} alt={app.displayName} className="h-10 w-10 rounded" />
                    ) : (
                      <div className="flex h-10 w-10 items-center justify-center rounded bg-[hsl(var(--muted))] text-lg font-bold">
                        {app.displayName.charAt(0)}
                      </div>
                    )}
                    <div>
                      <CardTitle className="text-base">{app.displayName}</CardTitle>
                      <p className="text-xs text-[hsl(var(--muted-foreground))]">{app.chartName}</p>
                    </div>
                  </div>
                  <AppCategoryBadge category={app.category} />
                </div>
              </CardHeader>
              <CardContent>
                <p className="text-sm text-[hsl(var(--muted-foreground))] line-clamp-2">
                  {app.description}
                </p>
                <div className="mt-3 flex items-center justify-between">
                  {app.isFeatured && <Badge>{t('appstore.catalog.featured')}</Badge>}
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}

Component.displayName = 'CatalogPage';

import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useParams, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { ArrowLeft, Download } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { appstoreApi } from '../api/appstoreApi';
import { AppCategoryBadge } from './AppCategoryBadge';
import { InstallAppDialog } from './InstallAppDialog';

export function Component() {
  const { t } = useTranslation();
  const { appId } = useParams<{ appId: string }>();
  const navigate = useNavigate();
  const [showInstallDialog, setShowInstallDialog] = useState(false);

  const { data: app, isLoading } = useQuery({
    queryKey: ['appstore', 'catalog', appId],
    queryFn: () => appstoreApi.getAppDetail(appId!),
    enabled: !!appId,
  });

  if (isLoading) return <LoadingSkeleton type="detail" />;
  if (!app) return null;

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={() => navigate('/appstore')}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <div className="flex items-center gap-3 flex-1">
          {app.iconUrl ? (
            <img src={app.iconUrl} alt={app.displayName} className="h-12 w-12 rounded" />
          ) : (
            <div className="flex h-12 w-12 items-center justify-center rounded bg-[hsl(var(--muted))] text-xl font-bold">
              {app.displayName.charAt(0)}
            </div>
          )}
          <div>
            <h1 className="text-2xl font-bold">{app.displayName}</h1>
            <p className="text-sm text-[hsl(var(--muted-foreground))]">{app.description}</p>
          </div>
        </div>
        <Button onClick={() => setShowInstallDialog(true)}>
          <Download className="mr-2 h-4 w-4" />
          {t('appstore.detail.install')}
        </Button>
      </div>

      <div className="flex items-center gap-2">
        <AppCategoryBadge category={app.category} />
        {app.keywords.map((kw) => (
          <Badge key={kw} variant="outline">
            {kw}
          </Badge>
        ))}
      </div>

      <Tabs defaultValue="readme">
        <TabsList>
          <TabsTrigger value="readme">{t('appstore.detail.readme')}</TabsTrigger>
          <TabsTrigger value="versions">{t('appstore.detail.versions')}</TabsTrigger>
        </TabsList>
        <TabsContent value="readme">
          <Card>
            <CardContent className="pt-6">
              {app.readme ? (
                <div className="prose prose-sm max-w-none dark:prose-invert whitespace-pre-wrap">
                  {app.readme}
                </div>
              ) : (
                <p className="text-sm text-[hsl(var(--muted-foreground))]">
                  {t('appstore.detail.noReadme')}
                </p>
              )}
            </CardContent>
          </Card>
        </TabsContent>
        <TabsContent value="versions">
          <Card>
            <CardHeader>
              <CardTitle>{t('appstore.detail.versionHistory')}</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>{t('appstore.detail.chartVersion')}</TableHead>
                    <TableHead>{t('appstore.detail.appVersion')}</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {app.versions.map((v) => (
                    <TableRow key={v.chartVersion}>
                      <TableCell className="font-mono">{v.chartVersion}</TableCell>
                      <TableCell>{v.appVersion}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      <InstallAppDialog
        open={showInstallDialog}
        onOpenChange={setShowInstallDialog}
        appId={app.id}
        appName={app.chartName}
        versions={app.versions}
      />
    </div>
  );
}

Component.displayName = 'AppDetailPage';

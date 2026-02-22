import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useParams, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { ArrowLeft, ArrowUpCircle, Trash2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
  DialogDescription,
} from '@/components/ui/dialog';
import { Label } from '@/components/ui/label';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { ConfirmDialog } from '@/components/shared/ConfirmDialog';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { appstoreApi } from '../api/appstoreApi';
import type { ReleaseStatus } from '../types/appstore';

function ReleaseStatusBadge({ status }: { status: ReleaseStatus }) {
  const variantMap: Record<ReleaseStatus, 'default' | 'secondary' | 'destructive' | 'outline'> = {
    DEPLOYED: 'secondary',
    PENDING_INSTALL: 'default',
    PENDING_UPGRADE: 'default',
    PENDING_ROLLBACK: 'default',
    UNINSTALLING: 'outline',
    FAILED: 'destructive',
    SUPERSEDED: 'outline',
  };
  return <Badge variant={variantMap[status]}>{status}</Badge>;
}

export function Component() {
  const { t } = useTranslation();
  const { releaseName } = useParams<{ releaseName: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [showUpgradeDialog, setShowUpgradeDialog] = useState(false);
  const [showUninstallDialog, setShowUninstallDialog] = useState(false);
  const [upgradeVersion, setUpgradeVersion] = useState('');
  const [upgradeValues, setUpgradeValues] = useState('');

  const { data: release, isLoading } = useQuery({
    queryKey: ['appstore', 'releases', releaseName],
    queryFn: () => appstoreApi.getRelease(releaseName!),
    enabled: !!releaseName,
  });

  const upgradeMutation = useMutation({
    mutationFn: () =>
      appstoreApi.upgradeRelease(releaseName!, {
        chartVersion: upgradeVersion || undefined,
        values: upgradeValues || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appstore', 'releases', releaseName] });
      setShowUpgradeDialog(false);
    },
  });

  const uninstallMutation = useMutation({
    mutationFn: () => appstoreApi.uninstallRelease(releaseName!),
    onSuccess: () => {
      navigate('/appstore/releases');
    },
  });

  if (isLoading) return <LoadingSkeleton type="detail" />;
  if (!release) return null;

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={() => navigate('/appstore/releases')}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <div className="flex-1">
          <h1 className="text-2xl font-bold">{release.releaseName}</h1>
          <p className="text-sm text-[hsl(var(--muted-foreground))]">{release.chartName}</p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => setShowUpgradeDialog(true)}>
            <ArrowUpCircle className="mr-2 h-4 w-4" />
            {t('appstore.releases.upgrade')}
          </Button>
          <Button variant="destructive" onClick={() => setShowUninstallDialog(true)}>
            <Trash2 className="mr-2 h-4 w-4" />
            {t('appstore.releases.uninstall')}
          </Button>
        </div>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('appstore.releases.info')}</CardTitle>
        </CardHeader>
        <CardContent>
          <dl className="grid grid-cols-2 gap-4 text-sm md:grid-cols-4">
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('common.status')}</dt>
              <dd>
                <ReleaseStatusBadge status={release.status} />
              </dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('appstore.releases.chartVersion')}
              </dt>
              <dd className="font-mono">{release.chartVersion}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('appstore.releases.appVersion')}
              </dt>
              <dd className="font-mono">{release.appVersion}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('appstore.releases.revision')}
              </dt>
              <dd>{release.revision}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">
                {t('appstore.releases.cluster')}
              </dt>
              <dd>{release.clusterId}</dd>
            </div>
            <div>
              <dt className="text-[hsl(var(--muted-foreground))]">{t('common.namespace')}</dt>
              <dd>{release.namespace}</dd>
            </div>
          </dl>
        </CardContent>
      </Card>

      {release.notes && (
        <Card>
          <CardHeader>
            <CardTitle>{t('appstore.releases.notes')}</CardTitle>
          </CardHeader>
          <CardContent>
            <pre className="whitespace-pre-wrap text-xs font-mono bg-[hsl(var(--muted))] p-4 rounded-md">
              {release.notes}
            </pre>
          </CardContent>
        </Card>
      )}

      <Dialog open={showUpgradeDialog} onOpenChange={setShowUpgradeDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{t('appstore.releases.upgrade')}</DialogTitle>
            <DialogDescription>{t('appstore.releases.upgradeDescription')}</DialogDescription>
          </DialogHeader>
          <div className="grid gap-4 py-4">
            <div className="grid gap-2">
              <Label>{t('appstore.releases.newVersion')}</Label>
              <Input
                value={upgradeVersion}
                onChange={(e) => setUpgradeVersion(e.target.value)}
                placeholder={release.chartVersion}
              />
            </div>
            <div className="grid gap-2">
              <Label>{t('appstore.install.values')}</Label>
              <Textarea
                value={upgradeValues}
                onChange={(e) => setUpgradeValues(e.target.value)}
                placeholder={t('appstore.valuesPlaceholder')}
                className="font-mono text-xs"
                rows={6}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowUpgradeDialog(false)}>
              {t('common.cancel')}
            </Button>
            <Button onClick={() => upgradeMutation.mutate()} disabled={upgradeMutation.isPending}>
              {t('appstore.releases.upgrade')}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog
        open={showUninstallDialog}
        onOpenChange={setShowUninstallDialog}
        title={t('appstore.releases.uninstallTitle')}
        description={t('appstore.releases.uninstallDescription', { name: release.releaseName })}
        onConfirm={() => uninstallMutation.mutate()}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'ReleaseDetailPage';

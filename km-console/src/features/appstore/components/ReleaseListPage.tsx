import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Trash2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { ConfirmDialog } from '@/components/shared/ConfirmDialog';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { EmptyState } from '@/components/shared/EmptyState';
import { formatAge } from '@/lib/utils/format';
import { appstoreApi } from '../api/appstoreApi';
import type { AppRelease, ReleaseStatus } from '../types/appstore';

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
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [deleteTarget, setDeleteTarget] = useState<AppRelease | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['appstore', 'releases'],
    queryFn: () => appstoreApi.listReleases(),
  });

  const deleteMutation = useMutation({
    mutationFn: (name: string) => appstoreApi.uninstallRelease(name),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appstore', 'releases'] });
      setDeleteTarget(null);
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const releases = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('appstore.releases.title')}</h1>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('appstore.releases.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {releases.length === 0 ? (
            <EmptyState
              title={t('appstore.releases.empty')}
              description={t('appstore.releases.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('appstore.releases.app')}</TableHead>
                  <TableHead>{t('common.status')}</TableHead>
                  <TableHead>{t('appstore.releases.chartVersion')}</TableHead>
                  <TableHead>{t('appstore.releases.cluster')}</TableHead>
                  <TableHead>{t('common.namespace')}</TableHead>
                  <TableHead>{t('appstore.releases.revision')}</TableHead>
                  <TableHead>{t('appstore.releases.updated')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {releases.map((release) => (
                  <TableRow
                    key={release.id}
                    className="cursor-pointer"
                    onClick={() => navigate(`/appstore/releases/${release.releaseName}`)}
                  >
                    <TableCell className="font-medium">{release.releaseName}</TableCell>
                    <TableCell>{release.chartName}</TableCell>
                    <TableCell>
                      <ReleaseStatusBadge status={release.status} />
                    </TableCell>
                    <TableCell className="font-mono text-xs">{release.chartVersion}</TableCell>
                    <TableCell>{release.clusterId}</TableCell>
                    <TableCell>{release.namespace}</TableCell>
                    <TableCell>{release.revision}</TableCell>
                    <TableCell>{formatAge(release.updatedAt)}</TableCell>
                    <TableCell className="text-right">
                      <Button
                        variant="ghost"
                        size="icon"
                        onClick={(e) => {
                          e.stopPropagation();
                          setDeleteTarget(release);
                        }}
                      >
                        <Trash2 className="h-4 w-4 text-destructive" />
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('appstore.releases.uninstallTitle')}
        description={t('appstore.releases.uninstallDescription', { name: deleteTarget?.releaseName })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(deleteTarget.releaseName)}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'ReleaseListPage';

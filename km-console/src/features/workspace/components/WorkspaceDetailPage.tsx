import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useParams, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Trash2, ArrowLeft } from 'lucide-react';
import { useState } from 'react';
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
import { ConfirmDialog } from '@/components/shared/ConfirmDialog';
import { queryKeys } from '@/lib/query/queryKeys';
import { workspaceApi } from '../api/workspaceApi';

export function Component() {
  const { workspaceId } = useParams<{ workspaceId: string }>();
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);

  const { data: workspace, isLoading } = useQuery({
    queryKey: queryKeys.workspaces.detail(workspaceId!),
    queryFn: () => workspaceApi.getById(workspaceId!),
    enabled: !!workspaceId,
  });

  const { data: members } = useQuery({
    queryKey: queryKeys.workspaces.members(workspaceId!),
    queryFn: () => workspaceApi.listMembers(workspaceId!),
    enabled: !!workspaceId,
  });

  const { data: namespaces } = useQuery({
    queryKey: queryKeys.workspaces.namespaces(workspaceId!),
    queryFn: () => workspaceApi.listNamespaces(workspaceId!),
    enabled: !!workspaceId,
  });

  const { data: quota } = useQuery({
    queryKey: queryKeys.workspaces.quota(workspaceId!),
    queryFn: () => workspaceApi.getQuota(workspaceId!),
    enabled: !!workspaceId,
  });

  const deleteMutation = useMutation({
    mutationFn: () => workspaceApi.delete(workspaceId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.workspaces.all });
      navigate('/workspaces');
    },
  });

  if (isLoading) return <LoadingSkeleton type="card-grid" count={2} />;
  if (!workspace) return null;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <Button variant="ghost" size="icon" onClick={() => navigate('/workspaces')}>
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div>
            <h1 className="text-2xl font-bold">{workspace.displayName ?? workspace.name}</h1>
            <p className="text-sm text-[hsl(var(--muted-foreground))]">{workspace.name}</p>
          </div>
          <Badge variant={workspace.status === 'ACTIVE' ? 'default' : 'secondary'}>
            {workspace.status}
          </Badge>
        </div>
        <Button variant="destructive" onClick={() => setShowDeleteDialog(true)}>
          <Trash2 className="mr-2 h-4 w-4" />
          {t('workspace.delete.button')}
        </Button>
      </div>

      {workspace.description && (
        <p className="text-[hsl(var(--muted-foreground))]">{workspace.description}</p>
      )}

      <Tabs defaultValue="members">
        <TabsList>
          <TabsTrigger value="members">{t('workspace.tabs.members')}</TabsTrigger>
          <TabsTrigger value="namespaces">{t('workspace.tabs.namespaces')}</TabsTrigger>
          <TabsTrigger value="quota">{t('workspace.tabs.quota')}</TabsTrigger>
        </TabsList>

        <TabsContent value="members">
          <Card>
            <CardHeader>
              <CardTitle>{t('workspace.members.title')}</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>{t('workspace.members.userId')}</TableHead>
                    <TableHead>{t('workspace.members.roleId')}</TableHead>
                    <TableHead>{t('workspace.members.joinedAt')}</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {(members ?? []).map((m) => (
                    <TableRow key={m.id}>
                      <TableCell>{m.userId}</TableCell>
                      <TableCell>{m.roleId}</TableCell>
                      <TableCell>{new Date(m.joinedAt).toLocaleDateString()}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="namespaces">
          <Card>
            <CardHeader>
              <CardTitle>{t('workspace.namespaces.title')}</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>{t('workspace.namespaces.clusterId')}</TableHead>
                    <TableHead>{t('workspace.namespaces.namespace')}</TableHead>
                    <TableHead>{t('workspace.namespaces.managed')}</TableHead>
                    <TableHead>{t('workspace.namespaces.createdAt')}</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {(namespaces ?? []).map((ns) => (
                    <TableRow key={ns.id}>
                      <TableCell>{ns.clusterId}</TableCell>
                      <TableCell className="font-mono">{ns.namespace}</TableCell>
                      <TableCell>
                        <Badge variant={ns.isManaged ? 'default' : 'secondary'}>
                          {ns.isManaged ? t('common.yes') : t('common.no')}
                        </Badge>
                      </TableCell>
                      <TableCell>{new Date(ns.createdAt).toLocaleDateString()}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="quota">
          <Card>
            <CardHeader>
              <CardTitle>{t('workspace.quota.title')}</CardTitle>
            </CardHeader>
            <CardContent>
              {quota ? (
                <div className="grid grid-cols-2 gap-4 md:grid-cols-3">
                  <QuotaItem
                    label={t('workspace.quota.cpu')}
                    value={quota.cpuLimit ?? t('common.unlimited')}
                  />
                  <QuotaItem
                    label={t('workspace.quota.memory')}
                    value={quota.memoryLimit ?? t('common.unlimited')}
                  />
                  <QuotaItem
                    label={t('workspace.quota.pods')}
                    value={quota.podLimit != null ? String(quota.podLimit) : t('common.unlimited')}
                  />
                  <QuotaItem
                    label={t('workspace.quota.namespaces')}
                    value={String(quota.namespaceLimit)}
                  />
                  <QuotaItem
                    label={t('workspace.quota.storage')}
                    value={quota.storageLimit ?? t('common.unlimited')}
                  />
                </div>
              ) : (
                <p className="text-sm text-[hsl(var(--muted-foreground))]">
                  {t('workspace.quota.notSet')}
                </p>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      <ConfirmDialog
        open={showDeleteDialog}
        title={t('workspace.delete.title')}
        description={t('workspace.delete.description', { name: workspace.name })}
        onConfirm={() => deleteMutation.mutate()}
        onCancel={() => setShowDeleteDialog(false)}
        loading={deleteMutation.isPending}
      />
    </div>
  );
}

Component.displayName = 'WorkspaceDetailPage';

function QuotaItem({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-md border border-[hsl(var(--border))] p-3">
      <p className="text-xs text-[hsl(var(--muted-foreground))]">{label}</p>
      <p className="mt-1 font-semibold">{value}</p>
    </div>
  );
}

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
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
import { devopsApi } from '../api/devopsApi';
import { GitRepositoryCreateDialog } from './GitRepositoryCreateDialog';
import type { GitRepository } from '../types/devops';

export function Component() {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<GitRepository | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['devops', 'git-repositories'],
    queryFn: () => devopsApi.listGitRepositories(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => devopsApi.deleteGitRepository(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['devops', 'git-repositories'] });
      setDeleteTarget(null);
    },
  });

  if (isLoading) return <LoadingSkeleton type="table" />;

  const repos = data?.items ?? [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{t('devops.gitRepos.title')}</h1>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="mr-2 h-4 w-4" />
          {t('devops.gitRepos.create')}
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>{t('devops.gitRepos.list')}</CardTitle>
        </CardHeader>
        <CardContent>
          {repos.length === 0 ? (
            <EmptyState
              title={t('devops.gitRepos.empty')}
              description={t('devops.gitRepos.emptyDescription')}
            />
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>{t('common.name')}</TableHead>
                  <TableHead>{t('devops.gitRepos.url')}</TableHead>
                  <TableHead>{t('devops.gitRepos.provider')}</TableHead>
                  <TableHead>{t('devops.gitRepos.defaultBranch')}</TableHead>
                  <TableHead>{t('common.age')}</TableHead>
                  <TableHead className="text-right">{t('common.actions')}</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {repos.map((repo) => (
                  <TableRow key={repo.id}>
                    <TableCell className="font-medium">{repo.name}</TableCell>
                    <TableCell className="max-w-xs truncate font-mono text-xs">
                      {repo.url}
                    </TableCell>
                    <TableCell>
                      <Badge variant="secondary">{repo.provider}</Badge>
                    </TableCell>
                    <TableCell>{repo.defaultBranch}</TableCell>
                    <TableCell>{formatAge(repo.createdAt)}</TableCell>
                    <TableCell className="text-right">
                      <Button variant="ghost" size="icon" onClick={() => setDeleteTarget(repo)}>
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

      <GitRepositoryCreateDialog open={showCreateDialog} onOpenChange={setShowCreateDialog} />

      <ConfirmDialog
        open={!!deleteTarget}
        onOpenChange={(open) => !open && setDeleteTarget(null)}
        title={t('devops.gitRepos.deleteTitle')}
        description={t('devops.gitRepos.deleteDescription', { name: deleteTarget?.name })}
        onConfirm={() => deleteTarget && deleteMutation.mutate(String(deleteTarget.id))}
        variant="destructive"
      />
    </div>
  );
}

Component.displayName = 'GitRepositoryListPage';

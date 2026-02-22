import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
  DialogDescription,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { devopsApi } from '../api/devopsApi';
import type { CreateGitRepositoryRequest, GitProvider } from '../types/devops';

type GitRepositoryCreateDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function GitRepositoryCreateDialog({ open, onOpenChange }: GitRepositoryCreateDialogProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [form, setForm] = useState<CreateGitRepositoryRequest>({
    name: '',
    url: '',
    provider: 'GITHUB',
    defaultBranch: 'main',
  });

  const mutation = useMutation({
    mutationFn: () => devopsApi.createGitRepository(form),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['devops', 'git-repositories'] });
      onOpenChange(false);
      setForm({ name: '', url: '', provider: 'GITHUB', defaultBranch: 'main' });
    },
  });

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle>{t('devops.gitRepos.create')}</DialogTitle>
          <DialogDescription>{t('devops.gitRepos.createDescription')}</DialogDescription>
        </DialogHeader>
        <div className="grid gap-4 py-4">
          <div className="grid gap-2">
            <Label htmlFor="repo-name">{t('common.name')}</Label>
            <Input
              id="repo-name"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
            />
          </div>
          <div className="grid gap-2">
            <Label htmlFor="repo-url">{t('devops.gitRepos.url')}</Label>
            <Input
              id="repo-url"
              value={form.url}
              onChange={(e) => setForm({ ...form, url: e.target.value })}
              placeholder="https://github.com/org/repo.git"
            />
          </div>
          <div className="grid gap-2">
            <Label>{t('devops.gitRepos.provider')}</Label>
            <Select
              value={form.provider}
              onValueChange={(v) => setForm({ ...form, provider: v as GitProvider })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="GITHUB">GitHub</SelectItem>
                <SelectItem value="GITLAB">GitLab</SelectItem>
                <SelectItem value="BITBUCKET">Bitbucket</SelectItem>
                <SelectItem value="GITEA">Gitea</SelectItem>
              </SelectContent>
            </Select>
          </div>
          <div className="grid gap-2">
            <Label htmlFor="default-branch">{t('devops.gitRepos.defaultBranch')}</Label>
            <Input
              id="default-branch"
              value={form.defaultBranch}
              onChange={(e) => setForm({ ...form, defaultBranch: e.target.value })}
            />
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            {t('common.cancel')}
          </Button>
          <Button
            onClick={() => mutation.mutate()}
            disabled={mutation.isPending || !form.name || !form.url}
          >
            {t('common.create')}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

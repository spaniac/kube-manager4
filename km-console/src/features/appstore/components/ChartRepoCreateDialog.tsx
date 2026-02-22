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
import { appstoreApi } from '../api/appstoreApi';
import type { CreateChartRepositoryRequest } from '../types/appstore';

type ChartRepoCreateDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function ChartRepoCreateDialog({ open, onOpenChange }: ChartRepoCreateDialogProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [form, setForm] = useState<CreateChartRepositoryRequest>({
    name: '',
    url: '',
    repoType: 'HELM',
  });

  const mutation = useMutation({
    mutationFn: () => appstoreApi.createRepository(form),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appstore', 'repositories'] });
      onOpenChange(false);
      setForm({ name: '', url: '', repoType: 'HELM' });
    },
  });

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle>{t('appstore.repos.create')}</DialogTitle>
          <DialogDescription>{t('appstore.repos.createDescription')}</DialogDescription>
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
            <Label htmlFor="repo-url">{t('appstore.repos.url')}</Label>
            <Input
              id="repo-url"
              value={form.url}
              onChange={(e) => setForm({ ...form, url: e.target.value })}
              placeholder="https://charts.example.com"
            />
          </div>
          <div className="grid gap-2">
            <Label>{t('appstore.repos.type')}</Label>
            <Select
              value={form.repoType}
              onValueChange={(v) => setForm({ ...form, repoType: v })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="HELM">Helm</SelectItem>
                <SelectItem value="OCI">OCI</SelectItem>
              </SelectContent>
            </Select>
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

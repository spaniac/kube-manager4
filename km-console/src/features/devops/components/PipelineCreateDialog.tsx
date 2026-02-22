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
import type { CreatePipelineRequest } from '../types/devops';

type PipelineCreateDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function PipelineCreateDialog({ open, onOpenChange }: PipelineCreateDialogProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [form, setForm] = useState<CreatePipelineRequest>({
    name: '',
    workspaceId: 0,
    clusterId: 0,
    namespace: '',
    pipelineType: 'BUILD',
    triggerType: 'MANUAL',
    gitRepoId: 0,
    gitBranch: 'main',
  });

  const mutation = useMutation({
    mutationFn: () => devopsApi.createPipeline(form),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['devops', 'pipelines'] });
      onOpenChange(false);
      setForm({
        name: '',
        workspaceId: 0,
        clusterId: 0,
        namespace: '',
        pipelineType: 'BUILD',
        triggerType: 'MANUAL',
        gitRepoId: 0,
        gitBranch: 'main',
      });
    },
  });

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle>{t('devops.pipelines.create')}</DialogTitle>
          <DialogDescription>{t('devops.pipelines.createDescription')}</DialogDescription>
        </DialogHeader>
        <div className="grid gap-4 py-4">
          <div className="grid gap-2">
            <Label htmlFor="name">{t('common.name')}</Label>
            <Input
              id="name"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
            />
          </div>
          <div className="grid gap-2">
            <Label htmlFor="clusterId">{t('devops.pipelines.cluster')}</Label>
            <Input
              id="clusterId"
              value={form.clusterId === 0 ? '' : String(form.clusterId)}
              onChange={(e) => setForm({ ...form, clusterId: Number(e.target.value) || 0 })}
            />
          </div>
          <div className="grid gap-2">
            <Label htmlFor="namespace">{t('common.namespace')}</Label>
            <Input
              id="namespace"
              value={form.namespace}
              onChange={(e) => setForm({ ...form, namespace: e.target.value })}
            />
          </div>
          <div className="grid gap-2">
            <Label>{t('devops.pipelines.type')}</Label>
            <Select
              value={form.pipelineType}
              onValueChange={(v) => setForm({ ...form, pipelineType: v })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="BUILD">{t('devops.pipelines.typeBuild')}</SelectItem>
                <SelectItem value="DEPLOY">{t('devops.pipelines.typeDeploy')}</SelectItem>
                <SelectItem value="BUILD_AND_DEPLOY">{t('devops.pipelines.typeBuildAndDeploy')}</SelectItem>
              </SelectContent>
            </Select>
          </div>
          <div className="grid gap-2">
            <Label>{t('devops.pipelines.trigger')}</Label>
            <Select
              value={form.triggerType}
              onValueChange={(v) => setForm({ ...form, triggerType: v })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="MANUAL">{t('devops.pipelines.triggerManual')}</SelectItem>
                <SelectItem value="WEBHOOK">{t('devops.pipelines.triggerWebhook')}</SelectItem>
                <SelectItem value="SCHEDULE">{t('devops.pipelines.triggerSchedule')}</SelectItem>
              </SelectContent>
            </Select>
          </div>
          <div className="grid gap-2">
            <Label htmlFor="gitBranch">{t('devops.pipelines.branch')}</Label>
            <Input
              id="gitBranch"
              value={form.gitBranch ?? ''}
              onChange={(e) => setForm({ ...form, gitBranch: e.target.value })}
            />
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            {t('common.cancel')}
          </Button>
          <Button onClick={() => mutation.mutate()} disabled={mutation.isPending || !form.name}>
            {t('common.create')}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

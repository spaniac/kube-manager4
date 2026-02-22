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
import { Textarea } from '@/components/ui/textarea';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { appstoreApi } from '../api/appstoreApi';
import type { AppVersion } from '../types/appstore';

type InstallAppDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  appId: number;
  appName: string;
  versions: AppVersion[];
};

export function InstallAppDialog({
  open,
  onOpenChange,
  appId,
  appName,
  versions,
}: InstallAppDialogProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [releaseName, setReleaseName] = useState(appName);
  const [version, setVersion] = useState(versions[0]?.chartVersion ?? '');
  const [clusterId, setClusterId] = useState('');
  const [namespace, setNamespace] = useState('default');
  const [values, setValues] = useState('');

  const mutation = useMutation({
    mutationFn: () =>
      appstoreApi.installApp({
        releaseName,
        chartName: appName,
        chartVersion: version,
        clusterId: Number(clusterId),
        namespace,
        values: values || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appstore', 'releases'] });
      onOpenChange(false);
    },
  });

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle>{t('appstore.install.title')}</DialogTitle>
          <DialogDescription>
            {t('appstore.install.description', { name: appName })}
          </DialogDescription>
        </DialogHeader>
        <div className="grid gap-4 py-4">
          <div className="grid gap-2">
            <Label htmlFor="release-name">{t('appstore.install.releaseName')}</Label>
            <Input
              id="release-name"
              value={releaseName}
              onChange={(e) => setReleaseName(e.target.value)}
            />
          </div>
          <div className="grid gap-2">
            <Label>{t('appstore.install.version')}</Label>
            <Select value={version} onValueChange={setVersion}>
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                {versions.map((v) => (
                  <SelectItem key={v.chartVersion} value={v.chartVersion}>
                    {v.chartVersion} ({t('appstore.detail.appVersion')}: {v.appVersion})
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
          <div className="grid gap-2">
            <Label htmlFor="cluster-id">{t('appstore.install.cluster')}</Label>
            <Input
              id="cluster-id"
              value={clusterId}
              onChange={(e) => setClusterId(e.target.value)}
            />
          </div>
          <div className="grid gap-2">
            <Label htmlFor="namespace">{t('common.namespace')}</Label>
            <Input
              id="namespace"
              value={namespace}
              onChange={(e) => setNamespace(e.target.value)}
            />
          </div>
          <div className="grid gap-2">
            <Label htmlFor="values">{t('appstore.install.values')}</Label>
            <Textarea
              id="values"
              value={values}
              onChange={(e) => setValues(e.target.value)}
              placeholder={t('appstore.valuesPlaceholder')}
              className="font-mono text-xs"
              rows={6}
            />
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            {t('common.cancel')}
          </Button>
          <Button
            onClick={() => mutation.mutate()}
            disabled={mutation.isPending || !releaseName || !clusterId}
          >
            {t('appstore.install.submit')}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

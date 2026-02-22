import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { RefreshCw } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { devopsApi } from '../api/devopsApi';

type ArgoCDAppSyncButtonProps = {
  appName: string;
};

export function ArgoCDAppSyncButton({ appName }: ArgoCDAppSyncButtonProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();

  const syncMutation = useMutation({
    mutationFn: () => devopsApi.syncArgoCDApplication(appName),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['devops', 'argocd'] });
    },
  });

  return (
    <Button
      variant="outline"
      size="sm"
      onClick={(e) => {
        e.stopPropagation();
        syncMutation.mutate();
      }}
      disabled={syncMutation.isPending}
    >
      <RefreshCw className={`mr-1 h-3 w-3 ${syncMutation.isPending ? 'animate-spin' : ''}`} />
      {t('devops.argocd.sync')}
    </Button>
  );
}

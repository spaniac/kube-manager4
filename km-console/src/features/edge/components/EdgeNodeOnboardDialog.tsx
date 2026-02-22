import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Copy, Check } from 'lucide-react';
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
import { edgeApi } from '../api/edgeApi';
import type { OnboardingToken } from '../types/edge';

type EdgeNodeOnboardDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function EdgeNodeOnboardDialog({ open, onOpenChange }: EdgeNodeOnboardDialogProps) {
  const { t } = useTranslation();
  const [clusterId, setClusterId] = useState('');
  const [result, setResult] = useState<OnboardingToken | null>(null);
  const [copied, setCopied] = useState(false);

  const mutation = useMutation({
    mutationFn: () => edgeApi.onboardNode(Number(clusterId)),
    onSuccess: (data) => {
      setResult(data);
    },
  });

  const handleCopy = async () => {
    if (result?.installCommand) {
      await navigator.clipboard.writeText(result.installCommand);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  const handleClose = (open: boolean) => {
    if (!open) {
      setClusterId('');
      setResult(null);
      setCopied(false);
    }
    onOpenChange(open);
  };

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-[600px]">
        <DialogHeader>
          <DialogTitle>{t('edge.nodes.onboard')}</DialogTitle>
          <DialogDescription>{t('edge.nodes.onboardDescription')}</DialogDescription>
        </DialogHeader>

        {!result ? (
          <>
            <div className="grid gap-4 py-4">
              <div className="grid gap-2">
                <Label htmlFor="cluster-id">{t('edge.nodes.cluster')}</Label>
                <Input
                  id="cluster-id"
                  type="number"
                  value={clusterId}
                  onChange={(e) => setClusterId(e.target.value)}
                  placeholder={t('edge.nodes.clusterPlaceholder')}
                />
              </div>
            </div>
            <DialogFooter>
              <Button variant="outline" onClick={() => handleClose(false)}>
                {t('common.cancel')}
              </Button>
              <Button onClick={() => mutation.mutate()} disabled={mutation.isPending || !clusterId}>
                {t('edge.nodes.generateToken')}
              </Button>
            </DialogFooter>
          </>
        ) : (
          <>
            <div className="grid gap-4 py-4">
              <div className="grid gap-2">
                <Label>{t('edge.nodes.token')}</Label>
                <code className="rounded bg-[hsl(var(--muted))] p-2 text-xs font-mono break-all">
                  {result.token}
                </code>
              </div>
              <div className="grid gap-2">
                <Label>{t('edge.nodes.cloudCoreAddress')}</Label>
                <p className="text-sm font-mono">{result.cloudCoreAddress}</p>
              </div>
              <div className="grid gap-2">
                <Label>{t('edge.nodes.nodeName')}</Label>
                <p className="text-sm">{result.nodeName}</p>
              </div>
              <div className="grid gap-2">
                <Label>{t('edge.nodes.expiresAt')}</Label>
                <p className="text-sm">{new Date(result.expiresAt).toLocaleString()}</p>
              </div>
              <div className="grid gap-2">
                <Label>{t('edge.nodes.installCommand')}</Label>
                <div className="relative">
                  <pre className="rounded bg-[hsl(var(--muted))] p-3 text-xs font-mono whitespace-pre-wrap pr-10">
                    {result.installCommand}
                  </pre>
                  <Button
                    variant="ghost"
                    size="icon"
                    className="absolute right-1 top-1"
                    onClick={handleCopy}
                  >
                    {copied ? <Check className="h-4 w-4" /> : <Copy className="h-4 w-4" />}
                  </Button>
                </div>
              </div>
            </div>
            <DialogFooter>
              <Button onClick={() => handleClose(false)}>{t('common.confirm')}</Button>
            </DialogFooter>
          </>
        )}
      </DialogContent>
    </Dialog>
  );
}

import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
  DialogDescription,
} from '@/components/ui/dialog';
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { queryKeys } from '@/lib/query/queryKeys';
import { monitoringApi } from '../api/monitoringApi';

const schema = z.object({
  name: z.string().min(1).max(100),
  description: z.string().max(500).optional(),
  clusterId: z.coerce.number().min(1),
  promqlExpr: z.string().min(1),
  duration: z.string().min(1),
  severity: z.enum(['CRITICAL', 'WARNING', 'INFO']),
});

type FormValues = z.infer<typeof schema>;

type AlertRuleCreateDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function AlertRuleCreateDialog({ open, onOpenChange }: AlertRuleCreateDialogProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: '',
      description: '',
      clusterId: 0,
      promqlExpr: '',
      duration: '5m',
      severity: 'WARNING',
    },
  });

  const createMutation = useMutation({
    mutationFn: monitoringApi.createAlertRule,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.monitoring.alertRules() });
      onOpenChange(false);
      form.reset();
    },
  });

  const onSubmit = (values: FormValues) => {
    createMutation.mutate(values);
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>{t('monitoring.alertRules.create')}</DialogTitle>
          <DialogDescription>{t('monitoring.alertRules.createDescription')}</DialogDescription>
        </DialogHeader>
        <Form {...form}>
          <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
            <FormField
              control={form.control}
              name="name"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>{t('common.name')}</FormLabel>
                  <FormControl>
                    <Input placeholder={t('monitoring.alertRules.namePlaceholder')} {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="clusterId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>{t('monitoring.cluster')}</FormLabel>
                  <FormControl>
                    <Input type="number" placeholder={t('monitoring.clusterIdPlaceholder')} {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="promqlExpr"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>{t('monitoring.alertRules.query')}</FormLabel>
                  <FormControl>
                    <Textarea placeholder="PromQL expression" className="font-mono text-sm" {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <div className="grid grid-cols-2 gap-4">
              <FormField
                control={form.control}
                name="duration"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>{t('monitoring.alertRules.duration')}</FormLabel>
                    <FormControl>
                      <Input placeholder="5m" {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="severity"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>{t('monitoring.alertRules.severity')}</FormLabel>
                    <Select onValueChange={field.onChange} defaultValue={field.value}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        <SelectItem value="CRITICAL">{t('monitoring.alertRules.severityCritical')}</SelectItem>
                        <SelectItem value="WARNING">{t('monitoring.alertRules.severityWarning')}</SelectItem>
                        <SelectItem value="INFO">{t('monitoring.alertRules.severityInfo')}</SelectItem>
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>
            <FormField
              control={form.control}
              name="description"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>{t('monitoring.dashboards.description')}</FormLabel>
                  <FormControl>
                    <Textarea {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <DialogFooter>
              <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                {t('common.cancel')}
              </Button>
              <Button type="submit" disabled={createMutation.isPending}>
                {createMutation.isPending ? t('common.creating') : t('common.create')}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  );
}

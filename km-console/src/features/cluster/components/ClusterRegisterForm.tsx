import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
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
import { clusterApi } from '../api/clusterApi';

const registerClusterSchema = z.object({
  name: z
    .string()
    .min(1, '클러스터 이름은 필수입니다.')
    .max(100)
    .regex(/^[a-z0-9][a-z0-9-]*[a-z0-9]$/, 'K8s 네이밍 규칙을 따라야 합니다.'),
  displayName: z.string().max(200).optional(),
  description: z.string().max(500).optional(),
  type: z.enum(['K8S', 'KUBEEDGE']),
  connectionType: z.enum(['DIRECT', 'TUNNEL']),
  kubeConfig: z
    .string()
    .min(1, 'Kubeconfig는 필수입니다.'),
});

type RegisterClusterFormData = z.infer<typeof registerClusterSchema>;

export function ClusterRegisterForm() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const form = useForm<RegisterClusterFormData>({
    resolver: zodResolver(registerClusterSchema),
    defaultValues: {
      name: '',
      displayName: '',
      description: '',
      type: 'K8S',
      connectionType: 'DIRECT',
      kubeConfig: '',
    },
  });

  const registerMutation = useMutation({
    mutationFn: clusterApi.register,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.clusters.lists() });
      toast.success(t('cluster.registerSuccess'));
      navigate('/clusters');
    },
    onError: () => {
      toast.error(t('error.generic'));
    },
  });

  function onSubmit(data: RegisterClusterFormData) {
    registerMutation.mutate(data);
  }

  return (
    <Form {...form}>
      <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-6 max-w-2xl">
        <FormField
          control={form.control}
          name="name"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{t('cluster.name')}</FormLabel>
              <FormControl>
                <Input placeholder="my-cluster" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="displayName"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{t('cluster.displayName')}</FormLabel>
              <FormControl>
                <Input placeholder="My Production Cluster" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="type"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Type</FormLabel>
              <Select onValueChange={field.onChange} defaultValue={field.value}>
                <FormControl>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  <SelectItem value="K8S">Kubernetes</SelectItem>
                  <SelectItem value="KUBEEDGE">KubeEdge</SelectItem>
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="connectionType"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{t('cluster.connectionType')}</FormLabel>
              <Select onValueChange={field.onChange} defaultValue={field.value}>
                <FormControl>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  <SelectItem value="DIRECT">Direct</SelectItem>
                  <SelectItem value="TUNNEL">Tunnel</SelectItem>
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="kubeConfig"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{t('cluster.kubeconfig')}</FormLabel>
              <FormControl>
                <Textarea
                  placeholder="apiVersion: v1&#10;kind: Config&#10;..."
                  className="min-h-[200px] font-mono text-xs"
                  {...field}
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <div className="flex gap-2">
          <Button type="submit" disabled={registerMutation.isPending}>
            {registerMutation.isPending ? t('common.loading') : t('cluster.register')}
          </Button>
          <Button type="button" variant="outline" onClick={() => navigate('/clusters')}>
            {t('common.cancel')}
          </Button>
        </div>
      </form>
    </Form>
  );
}

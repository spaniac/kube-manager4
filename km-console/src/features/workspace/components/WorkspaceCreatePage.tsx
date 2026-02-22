import { useMemo } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import { queryKeys } from '@/lib/query/queryKeys';
import { workspaceApi } from '../api/workspaceApi';

type FormValues = {
  name: string;
  displayName?: string;
  description?: string;
};

export function Component() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const schema = useMemo(() => z.object({
    name: z
      .string()
      .min(1)
      .max(63)
      .regex(
        /^[a-z0-9][a-z0-9-]*[a-z0-9]$|^[a-z0-9]$/,
        t('validation.workspaceNamePattern'),
      ),
    displayName: z.string().max(128).optional(),
    description: z.string().max(512).optional(),
  }), [t]);

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { name: '', displayName: '', description: '' },
  });

  const createMutation = useMutation({
    mutationFn: workspaceApi.create,
    onSuccess: (workspace) => {
      queryClient.invalidateQueries({ queryKey: queryKeys.workspaces.all });
      navigate(`/workspaces/${workspace.id}`);
    },
  });

  const onSubmit = (values: FormValues) => {
    createMutation.mutate(values);
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">{t('workspace.create')}</h1>

      <Card className="max-w-2xl">
        <CardHeader>
          <CardTitle>{t('workspace.createForm.title')}</CardTitle>
        </CardHeader>
        <CardContent>
          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
              <FormField
                control={form.control}
                name="name"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>{t('workspace.name')}</FormLabel>
                    <FormControl>
                      <Input placeholder="my-workspace" {...field} />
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
                    <FormLabel>{t('workspace.displayName')}</FormLabel>
                    <FormControl>
                      <Input placeholder={t('workspace.displayNamePlaceholder')} {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="description"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>{t('workspace.description')}</FormLabel>
                    <FormControl>
                      <Textarea placeholder={t('workspace.descriptionPlaceholder')} {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <div className="flex gap-3 pt-2">
                <Button type="submit" disabled={createMutation.isPending}>
                  {createMutation.isPending ? t('common.creating') : t('common.create')}
                </Button>
                <Button type="button" variant="outline" onClick={() => navigate('/workspaces')}>
                  {t('common.cancel')}
                </Button>
              </div>
            </form>
          </Form>
        </CardContent>
      </Card>
    </div>
  );
}

Component.displayName = 'WorkspaceCreatePage';

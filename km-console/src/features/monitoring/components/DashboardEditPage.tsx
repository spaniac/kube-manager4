import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Plus, Trash2, ArrowLeft, Save } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Label } from '@/components/ui/label';
import { LoadingSkeleton } from '@/components/shared/LoadingSkeleton';
import { queryKeys } from '@/lib/query/queryKeys';
import { monitoringApi } from '../api/monitoringApi';
import type { DashboardPanel } from '../types/monitoring';

type PanelFormData = Omit<DashboardPanel, 'id'> & { tempId: string };

export function Component() {
  const { dashboardId } = useParams<{ dashboardId: string }>();
  const { t } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const isEdit = !!dashboardId;

  const { data: existingDashboard, isLoading } = useQuery({
    queryKey: queryKeys.monitoring.dashboard(dashboardId!),
    queryFn: () => monitoringApi.getDashboard(dashboardId!),
    enabled: isEdit,
  });

  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [clusterId, setClusterId] = useState<number | ''>('');
  const [panels, setPanels] = useState<PanelFormData[]>([]);
  const [initialized, setInitialized] = useState(false);

  if (isEdit && existingDashboard && !initialized) {
    setName(existingDashboard.name);
    setDescription(existingDashboard.description ?? '');
    setClusterId(existingDashboard.clusterId);
    setPanels(
      existingDashboard.panels.map((p) => ({
        tempId: crypto.randomUUID(),
        title: p.title,
        panelType: p.panelType,
        promqlQuery: p.promqlQuery,
        positionX: p.positionX ?? 0,
        positionY: p.positionY ?? 0,
        width: p.width,
        height: p.height,
        sortOrder: p.sortOrder ?? 0,
      })),
    );
    setInitialized(true);
  }

  const createMutation = useMutation({
    mutationFn: () =>
      monitoringApi.createDashboard({
        name,
        description: description || undefined,
        clusterId: clusterId as number,
        panels: panels.map(({ tempId: _, ...p }) => p),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.monitoring.dashboards() });
      navigate('/monitoring/dashboards');
    },
  });

  const updateMutation = useMutation({
    mutationFn: () =>
      monitoringApi.updateDashboard(dashboardId!, {
        name,
        description: description || undefined,
        panels: panels.map(({ tempId: _, ...p }) => p),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: queryKeys.monitoring.dashboards() });
      navigate('/monitoring/dashboards');
    },
  });

  const addPanel = () => {
    setPanels((prev) => [
      ...prev,
      {
        tempId: crypto.randomUUID(),
        title: '',
        panelType: 'line',
        promqlQuery: '',
        positionX: 0,
        positionY: 0,
        width: 6,
        height: 300,
        sortOrder: prev.length,
      },
    ]);
  };

  const removePanel = (tempId: string) => {
    setPanels((prev) => prev.filter((p) => p.tempId !== tempId));
  };

  const updatePanel = (tempId: string, field: keyof PanelFormData, value: unknown) => {
    setPanels((prev) => prev.map((p) => (p.tempId === tempId ? { ...p, [field]: value } : p)));
  };

  const handleSave = () => {
    if (isEdit) {
      updateMutation.mutate();
    } else {
      createMutation.mutate();
    }
  };

  const isSaving = createMutation.isPending || updateMutation.isPending;

  if (isEdit && isLoading) return <LoadingSkeleton type="detail" />;

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-3">
        <Button variant="ghost" size="icon" onClick={() => navigate('/monitoring/dashboards')}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <h1 className="text-2xl font-bold">
          {isEdit ? t('monitoring.dashboards.edit') : t('monitoring.dashboards.create')}
        </h1>
      </div>

      <Card className="max-w-3xl">
        <CardHeader>
          <CardTitle>{t('monitoring.dashboards.basicInfo')}</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="space-y-2">
            <Label>{t('common.name')}</Label>
            <Input
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder={t('monitoring.namePlaceholder')}
            />
          </div>
          <div className="space-y-2">
            <Label>{t('monitoring.dashboards.description')}</Label>
            <Textarea value={description} onChange={(e) => setDescription(e.target.value)} />
          </div>
          {!isEdit && (
            <div className="space-y-2">
              <Label>{t('monitoring.cluster')}</Label>
              <Input
                value={clusterId}
                onChange={(e) => setClusterId(e.target.value ? Number(e.target.value) : '')}
                placeholder={t('monitoring.clusterIdPlaceholder')}
              />
            </div>
          )}
        </CardContent>
      </Card>

      <div className="flex items-center justify-between">
        <h2 className="text-xl font-semibold">{t('monitoring.dashboards.panels')}</h2>
        <Button variant="outline" onClick={addPanel}>
          <Plus className="mr-2 h-4 w-4" />
          {t('monitoring.dashboards.addPanel')}
        </Button>
      </div>

      {panels.map((panel) => (
        <Card key={panel.tempId}>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">
              {t('monitoring.dashboards.panel')}
            </CardTitle>
            <Button variant="ghost" size="icon" onClick={() => removePanel(panel.tempId)}>
              <Trash2 className="h-4 w-4 text-destructive" />
            </Button>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
              <div className="space-y-2">
                <Label>{t('monitoring.dashboards.panelTitle')}</Label>
                <Input
                  value={panel.title}
                  onChange={(e) => updatePanel(panel.tempId, 'title', e.target.value)}
                  placeholder={t('monitoring.panelTitlePlaceholder')}
                />
              </div>
              <div className="space-y-2">
                <Label>{t('monitoring.dashboards.chartType')}</Label>
                <Select
                  value={panel.panelType}
                  onValueChange={(v) => updatePanel(panel.tempId, 'panelType', v)}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="line">{t('monitoring.chartTypeLine')}</SelectItem>
                    <SelectItem value="area">{t('monitoring.chartTypeArea')}</SelectItem>
                    <SelectItem value="bar">{t('monitoring.chartTypeBar')}</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>
            <div className="space-y-2">
              <Label>{t('monitoring.dashboards.query')}</Label>
              <Textarea
                value={panel.promqlQuery}
                onChange={(e) => updatePanel(panel.tempId, 'promqlQuery', e.target.value)}
                placeholder="PromQL query"
                className="font-mono text-sm"
              />
            </div>
          </CardContent>
        </Card>
      ))}

      <div className="flex gap-3">
        <Button onClick={handleSave} disabled={isSaving || !name}>
          <Save className="mr-2 h-4 w-4" />
          {isSaving ? t('common.saving') : t('common.save')}
        </Button>
        <Button variant="outline" onClick={() => navigate('/monitoring/dashboards')}>
          {t('common.cancel')}
        </Button>
      </div>
    </div>
  );
}

Component.displayName = 'DashboardEditPage';

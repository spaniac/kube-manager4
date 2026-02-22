import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Plus, Trash2 } from 'lucide-react';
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
import { edgeApi } from '../api/edgeApi';
import type { DeviceModelProperty, PropertyType, AccessMode } from '../types/edge';

type DeviceModelCreateDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

const emptyProperty: DeviceModelProperty = {
  name: '',
  type: 'STRING',
  accessMode: 'READ_ONLY',
};

export function DeviceModelCreateDialog({ open, onOpenChange }: DeviceModelCreateDialogProps) {
  const { t } = useTranslation();
  const queryClient = useQueryClient();
  const [name, setName] = useState('');
  const [namespace, setNamespace] = useState('default');
  const [clusterId, setClusterId] = useState('');
  const [protocol, setProtocol] = useState('');
  const [description, setDescription] = useState('');
  const [properties, setProperties] = useState<DeviceModelProperty[]>([{ ...emptyProperty }]);

  const mutation = useMutation({
    mutationFn: () =>
      edgeApi.createDeviceModel({
        name,
        namespace,
        clusterId: Number(clusterId),
        protocol,
        description: description || undefined,
        properties,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['edge', 'device-models'] });
      onOpenChange(false);
      setName('');
      setNamespace('default');
      setClusterId('');
      setProtocol('');
      setDescription('');
      setProperties([{ ...emptyProperty }]);
    },
  });

  const addProperty = () => {
    setProperties([...properties, { ...emptyProperty }]);
  };

  const removeProperty = (index: number) => {
    setProperties(properties.filter((_, i) => i !== index));
  };

  const updateProperty = (index: number, field: keyof DeviceModelProperty, value: string) => {
    const updated = [...properties];
    updated[index] = { ...updated[index]!, [field]: value };
    setProperties(updated);
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[600px] max-h-[80vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>{t('edge.models.create')}</DialogTitle>
          <DialogDescription>{t('edge.models.createDescription')}</DialogDescription>
        </DialogHeader>
        <div className="grid gap-4 py-4">
          <div className="grid gap-2">
            <Label htmlFor="model-name">{t('common.name')}</Label>
            <Input id="model-name" value={name} onChange={(e) => setName(e.target.value)} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div className="grid gap-2">
              <Label htmlFor="model-ns">{t('common.namespace')}</Label>
              <Input
                id="model-ns"
                value={namespace}
                onChange={(e) => setNamespace(e.target.value)}
              />
            </div>
            <div className="grid gap-2">
              <Label htmlFor="model-cluster">{t('edge.models.cluster')}</Label>
              <Input
                id="model-cluster"
                type="number"
                value={clusterId}
                onChange={(e) => setClusterId(e.target.value)}
              />
            </div>
          </div>
          <div className="grid gap-2">
            <Label htmlFor="model-protocol">{t('edge.models.protocol')}</Label>
            <Input
              id="model-protocol"
              value={protocol}
              onChange={(e) => setProtocol(e.target.value)}
              placeholder={t('edge.models.protocolPlaceholder')}
            />
          </div>
          <div className="grid gap-2">
            <Label htmlFor="model-desc">{t('edge.models.description')}</Label>
            <Input
              id="model-desc"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>

          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <Label>{t('edge.models.properties')}</Label>
              <Button variant="outline" size="sm" onClick={addProperty}>
                <Plus className="mr-1 h-3 w-3" />
                {t('edge.models.addProperty')}
              </Button>
            </div>
            {properties.map((prop, index) => (
              <div key={index} className="grid grid-cols-[1fr_auto_auto_auto] gap-2 items-end">
                <div>
                  <Label className="text-xs">{t('common.name')}</Label>
                  <Input
                    value={prop.name}
                    onChange={(e) => updateProperty(index, 'name', e.target.value)}
                    className="h-8"
                  />
                </div>
                <div>
                  <Label className="text-xs">{t('edge.devices.propertyType')}</Label>
                  <Select
                    value={prop.type}
                    onValueChange={(v) => updateProperty(index, 'type', v as PropertyType)}
                  >
                    <SelectTrigger className="h-8 w-24">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="INT">INT</SelectItem>
                      <SelectItem value="FLOAT">FLOAT</SelectItem>
                      <SelectItem value="STRING">STRING</SelectItem>
                      <SelectItem value="BOOLEAN">BOOLEAN</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label className="text-xs">{t('edge.devices.accessMode')}</Label>
                  <Select
                    value={prop.accessMode}
                    onValueChange={(v) => updateProperty(index, 'accessMode', v as AccessMode)}
                  >
                    <SelectTrigger className="h-8 w-28">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="READ_ONLY">{t('edge.devices.accessModeReadOnly')}</SelectItem>
                      <SelectItem value="READ_WRITE">{t('edge.devices.accessModeReadWrite')}</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8"
                  onClick={() => removeProperty(index)}
                  disabled={properties.length <= 1}
                >
                  <Trash2 className="h-3 w-3" />
                </Button>
              </div>
            ))}
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            {t('common.cancel')}
          </Button>
          <Button
            onClick={() => mutation.mutate()}
            disabled={mutation.isPending || !name || !protocol || properties.some((p) => !p.name)}
          >
            {t('common.create')}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

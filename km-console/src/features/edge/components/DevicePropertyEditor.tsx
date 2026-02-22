import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Save } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { edgeApi } from '../api/edgeApi';
import type { PropertyResponse } from '../types/edge';

type DevicePropertyEditorProps = {
  deviceName: string;
  properties: PropertyResponse[];
  onSaved?: () => void;
};

export function DevicePropertyEditor({ deviceName, properties, onSaved }: DevicePropertyEditorProps) {
  const { t } = useTranslation();
  const [editedValues, setEditedValues] = useState<Record<string, string>>({});

  const mutation = useMutation({
    mutationFn: () => {
      const desiredProperties: Record<string, string> = {};
      for (const [name, value] of Object.entries(editedValues)) {
        desiredProperties[name] = value;
      }
      return edgeApi.updateDeviceProperties(deviceName, desiredProperties);
    },
    onSuccess: () => {
      setEditedValues({});
      onSaved?.();
    },
  });

  const hasChanges = Object.keys(editedValues).length > 0;

  return (
    <div className="space-y-4">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>{t('edge.devices.propertyName')}</TableHead>
            <TableHead>{t('edge.devices.reportedValue')}</TableHead>
            <TableHead>{t('edge.devices.desiredValue')}</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {properties.map((prop) => (
            <TableRow key={prop.name}>
              <TableCell className="font-medium">{prop.name}</TableCell>
              <TableCell className="font-mono text-xs">{prop.reported}</TableCell>
              <TableCell>
                <Input
                  value={editedValues[prop.name] ?? prop.desired}
                  onChange={(e) =>
                    setEditedValues({ ...editedValues, [prop.name]: e.target.value })
                  }
                  className="h-8 w-40"
                />
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
      {hasChanges && (
        <div className="flex justify-end">
          <Button onClick={() => mutation.mutate()} disabled={mutation.isPending} size="sm">
            <Save className="mr-2 h-4 w-4" />
            {t('common.save')}
          </Button>
        </div>
      )}
    </div>
  );
}

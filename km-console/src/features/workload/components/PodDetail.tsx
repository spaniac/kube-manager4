import { useTranslation } from 'react-i18next';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { StatusBadge } from '@/components/shared/StatusBadge';
import { LogViewer } from '@/components/shared/LogViewer';
import { PodTerminal } from '@/components/shared/PodTerminal';
import { formatAge } from '@/lib/utils/format';
import { getPodStatus, getPodReadyCount, getPodRestartCount } from '@/lib/utils/k8s';

type PodDetailProps = {
  pod: K8sPod;
  clusterId: string;
};

export function PodDetail({ pod, clusterId }: PodDetailProps) {
  const { t } = useTranslation();
  const firstContainer = pod.spec.containers[0]?.name ?? '';

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold">{pod.metadata.name}</h2>
          <p className="text-sm text-[hsl(var(--muted-foreground))]">{pod.metadata.namespace}</p>
        </div>
        <StatusBadge status={getPodStatus(pod)} />
      </div>

      <Card>
        <CardHeader>
          <CardTitle className="text-base">{t('common.overview')}</CardTitle>
        </CardHeader>
        <CardContent className="grid grid-cols-2 gap-4 text-sm md:grid-cols-4">
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">{t('common.ready')}</span>
            <p className="font-medium">{getPodReadyCount(pod)}</p>
          </div>
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">{t('workload.pod.restarts')}</span>
            <p className="font-medium">{getPodRestartCount(pod)}</p>
          </div>
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">{t('workload.pod.node')}</span>
            <p className="font-medium">{pod.spec.nodeName ?? '-'}</p>
          </div>
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">{t('common.createdAt')}</span>
            <p className="font-medium">{formatAge(pod.metadata.creationTimestamp)}</p>
          </div>
        </CardContent>
      </Card>

      <Tabs defaultValue="logs">
        <TabsList>
          <TabsTrigger value="logs">{t('workload.pod.logs')}</TabsTrigger>
          <TabsTrigger value="terminal">{t('workload.pod.exec')}</TabsTrigger>
          <TabsTrigger value="containers">{t('workload.pod.containers')}</TabsTrigger>
        </TabsList>
        <TabsContent value="logs">
          <LogViewer
            clusterId={clusterId}
            namespace={pod.metadata.namespace ?? 'default'}
            podName={pod.metadata.name}
            containerName={firstContainer}
          />
        </TabsContent>
        <TabsContent value="terminal">
          <PodTerminal
            clusterId={clusterId}
            namespace={pod.metadata.namespace ?? 'default'}
            podName={pod.metadata.name}
            containerName={firstContainer}
          />
        </TabsContent>
        <TabsContent value="containers">
          <div className="space-y-2">
            {pod.spec.containers.map((container) => (
              <Card key={container.name}>
                <CardContent className="flex items-center justify-between p-4">
                  <div>
                    <p className="font-medium">{container.name}</p>
                    <p className="text-sm text-[hsl(var(--muted-foreground))]">{container.image}</p>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </TabsContent>
      </Tabs>
    </div>
  );
}

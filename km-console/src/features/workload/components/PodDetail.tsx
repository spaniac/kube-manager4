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
          <CardTitle className="text-base">개요</CardTitle>
        </CardHeader>
        <CardContent className="grid grid-cols-2 gap-4 text-sm md:grid-cols-4">
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">Ready</span>
            <p className="font-medium">{getPodReadyCount(pod)}</p>
          </div>
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">재시작</span>
            <p className="font-medium">{getPodRestartCount(pod)}</p>
          </div>
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">노드</span>
            <p className="font-medium">{pod.spec.nodeName ?? '-'}</p>
          </div>
          <div>
            <span className="text-[hsl(var(--muted-foreground))]">Age</span>
            <p className="font-medium">{formatAge(pod.metadata.creationTimestamp)}</p>
          </div>
        </CardContent>
      </Card>

      <Tabs defaultValue="logs">
        <TabsList>
          <TabsTrigger value="logs">로그</TabsTrigger>
          <TabsTrigger value="terminal">터미널</TabsTrigger>
          <TabsTrigger value="containers">컨테이너</TabsTrigger>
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

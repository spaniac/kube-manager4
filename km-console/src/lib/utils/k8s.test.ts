import {
  getPodStatus,
  getPodReadyCount,
  getPodRestartCount,
  getDeploymentReadyCount,
  getStatefulSetReadyCount,
  getDaemonSetReadyCount,
  getJobStatus,
  getNodeStatus,
} from '@/lib/utils/k8s';
import { makePod, makeDeployment } from '@/__mocks__/fixtures';

describe('getPodStatus', () => {
  it('returns "Terminating" when deletionTimestamp is set', () => {
    const pod = makePod({
      metadata: {
        name: 'test',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
        deletionTimestamp: '2024-01-01T00:00:00Z',
      },
    });
    expect(getPodStatus(pod)).toBe('Terminating');
  });

  it('returns phase "Running" for a normal running pod', () => {
    const pod = makePod();
    expect(getPodStatus(pod)).toBe('Running');
  });

  it('returns waiting reason when container is waiting', () => {
    const pod = makePod({
      status: {
        phase: 'Pending',
        containerStatuses: [
          {
            name: 'app',
            ready: false,
            restartCount: 3,
            state: { waiting: { reason: 'CrashLoopBackOff' } },
            image: 'nginx:latest',
            imageID: '',
          },
        ],
      },
    });
    expect(getPodStatus(pod)).toBe('CrashLoopBackOff');
  });

  it('returns terminated reason when container is terminated', () => {
    const pod = makePod({
      status: {
        phase: 'Failed',
        containerStatuses: [
          {
            name: 'app',
            ready: false,
            restartCount: 0,
            state: { terminated: { reason: 'OOMKilled', exitCode: 137 } },
            image: 'nginx:latest',
            imageID: '',
          },
        ],
      },
    });
    expect(getPodStatus(pod)).toBe('OOMKilled');
  });

  it('returns "Unknown" when status is missing', () => {
    const pod: K8sPod = {
      apiVersion: 'v1',
      kind: 'Pod',
      metadata: {
        name: 'test',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
      },
      spec: { containers: [{ name: 'app', image: 'nginx' }] },
    };
    expect(getPodStatus(pod)).toBe('Unknown');
  });

  it('returns phase when no container status reason', () => {
    const pod = makePod({
      status: {
        phase: 'Succeeded',
        containerStatuses: [],
      },
    });
    expect(getPodStatus(pod)).toBe('Succeeded');
  });
});

describe('getPodReadyCount', () => {
  it('returns "1/1" for a single ready container', () => {
    const pod = makePod();
    expect(getPodReadyCount(pod)).toBe('1/1');
  });

  it('returns "0/1" when container is not ready', () => {
    const pod = makePod({
      status: {
        phase: 'Running',
        containerStatuses: [
          {
            name: 'app',
            ready: false,
            restartCount: 0,
            state: {},
            image: 'nginx:latest',
            imageID: '',
          },
        ],
      },
    });
    expect(getPodReadyCount(pod)).toBe('0/1');
  });

  it('returns "0/2" when no container statuses exist', () => {
    const pod = makePod({
      spec: {
        containers: [
          { name: 'a', image: 'img' },
          { name: 'b', image: 'img' },
        ],
      },
      status: { phase: 'Pending', containerStatuses: [] },
    });
    expect(getPodReadyCount(pod)).toBe('0/2');
  });

  it('returns correct count for multiple containers with mixed readiness', () => {
    const pod = makePod({
      spec: {
        containers: [
          { name: 'a', image: 'img' },
          { name: 'b', image: 'img' },
        ],
      },
      status: {
        phase: 'Running',
        containerStatuses: [
          { name: 'a', ready: true, restartCount: 0, state: {}, image: 'img', imageID: '' },
          { name: 'b', ready: false, restartCount: 0, state: {}, image: 'img', imageID: '' },
        ],
      },
    });
    expect(getPodReadyCount(pod)).toBe('1/2');
  });
});

describe('getPodRestartCount', () => {
  it('returns 0 for a pod with no restarts', () => {
    const pod = makePod();
    expect(getPodRestartCount(pod)).toBe(0);
  });

  it('returns total restart count across all containers', () => {
    const pod = makePod({
      spec: {
        containers: [
          { name: 'a', image: 'img' },
          { name: 'b', image: 'img' },
        ],
      },
      status: {
        phase: 'Running',
        containerStatuses: [
          { name: 'a', ready: true, restartCount: 3, state: {}, image: 'img', imageID: '' },
          { name: 'b', ready: true, restartCount: 2, state: {}, image: 'img', imageID: '' },
        ],
      },
    });
    expect(getPodRestartCount(pod)).toBe(5);
  });

  it('returns 0 when containerStatuses is missing', () => {
    const pod = makePod({ status: { phase: 'Pending', containerStatuses: [] } });
    expect(getPodRestartCount(pod)).toBe(0);
  });
});

describe('getDeploymentReadyCount', () => {
  it('returns "3/3" for a fully available deployment', () => {
    const dep = makeDeployment();
    expect(getDeploymentReadyCount(dep)).toBe('3/3');
  });

  it('returns "1/3" when only 1 replica is available', () => {
    const dep = makeDeployment({
      status: { replicas: 3, readyReplicas: 1, availableReplicas: 1, updatedReplicas: 1 },
    });
    expect(getDeploymentReadyCount(dep)).toBe('1/3');
  });

  it('returns "0/0" when spec.replicas is undefined and no available', () => {
    const dep: K8sDeployment = {
      apiVersion: 'apps/v1',
      kind: 'Deployment',
      metadata: {
        name: 'dep',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
      },
      spec: {
        selector: { matchLabels: {} },
        template: { metadata: { labels: {} }, spec: { containers: [] } },
      },
      status: {},
    };
    expect(getDeploymentReadyCount(dep)).toBe('0/0');
  });
});

describe('getStatefulSetReadyCount', () => {
  it('returns "2/3" when 2 of 3 replicas are ready', () => {
    const sts: K8sStatefulSet = {
      apiVersion: 'apps/v1',
      kind: 'StatefulSet',
      metadata: {
        name: 'sts',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
      },
      spec: {
        replicas: 3,
        selector: { matchLabels: {} },
        template: { metadata: { labels: {} }, spec: { containers: [] } },
        serviceName: 'svc',
      },
      status: { replicas: 3, readyReplicas: 2, currentReplicas: 2, updatedReplicas: 3 },
    };
    expect(getStatefulSetReadyCount(sts)).toBe('2/3');
  });

  it('returns "0/0" when status is missing', () => {
    const sts: K8sStatefulSet = {
      apiVersion: 'apps/v1',
      kind: 'StatefulSet',
      metadata: {
        name: 'sts',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
      },
      spec: {
        replicas: 0,
        selector: { matchLabels: {} },
        template: { metadata: { labels: {} }, spec: { containers: [] } },
        serviceName: 'svc',
      },
      status: {},
    };
    expect(getStatefulSetReadyCount(sts)).toBe('0/0');
  });
});

describe('getDaemonSetReadyCount', () => {
  it('returns "3/3" when all nodes are ready', () => {
    const ds: K8sDaemonSet = {
      apiVersion: 'apps/v1',
      kind: 'DaemonSet',
      metadata: {
        name: 'ds',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
      },
      spec: {
        selector: { matchLabels: {} },
        template: { metadata: { labels: {} }, spec: { containers: [] } },
      },
      status: {
        desiredNumberScheduled: 3,
        currentNumberScheduled: 3,
        numberMisscheduled: 0,
        numberReady: 3,
        numberAvailable: 3,
      },
    };
    expect(getDaemonSetReadyCount(ds)).toBe('3/3');
  });

  it('returns "1/3" when only 1 is ready', () => {
    const ds: K8sDaemonSet = {
      apiVersion: 'apps/v1',
      kind: 'DaemonSet',
      metadata: {
        name: 'ds',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
      },
      spec: {
        selector: { matchLabels: {} },
        template: { metadata: { labels: {} }, spec: { containers: [] } },
      },
      status: {
        desiredNumberScheduled: 3,
        currentNumberScheduled: 3,
        numberMisscheduled: 0,
        numberReady: 1,
        numberAvailable: 1,
      },
    };
    expect(getDaemonSetReadyCount(ds)).toBe('1/3');
  });
});

describe('getJobStatus', () => {
  function makeJob(overrides: Partial<K8sJob> = {}): K8sJob {
    return {
      apiVersion: 'batch/v1',
      kind: 'Job',
      metadata: {
        name: 'job',
        namespace: 'default',
        uid: 'uid-1',
        resourceVersion: '1',
        creationTimestamp: '',
      },
      spec: { template: { spec: { containers: [] } } },
      status: {},
      ...overrides,
    };
  }

  it('returns "Completed" when Complete condition is True', () => {
    const job = makeJob({
      status: { conditions: [{ type: 'Complete', status: 'True', lastTransitionTime: '' }] },
    });
    expect(getJobStatus(job)).toBe('Completed');
  });

  it('returns "Failed" when Failed condition is True', () => {
    const job = makeJob({
      status: { conditions: [{ type: 'Failed', status: 'True', lastTransitionTime: '' }] },
    });
    expect(getJobStatus(job)).toBe('Failed');
  });

  it('returns "Running" when active > 0', () => {
    const job = makeJob({ status: { active: 2, conditions: [] } });
    expect(getJobStatus(job)).toBe('Running');
  });

  it('returns "Pending" when no conditions and active is 0', () => {
    const job = makeJob({ status: { active: 0, conditions: [] } });
    expect(getJobStatus(job)).toBe('Pending');
  });

  it('returns "Pending" when status is empty', () => {
    const job = makeJob({ status: {} });
    expect(getJobStatus(job)).toBe('Pending');
  });
});

describe('getNodeStatus', () => {
  function makeNode(readyStatus: string): K8sNode {
    return {
      apiVersion: 'v1',
      kind: 'Node',
      metadata: { name: 'node-1', uid: 'uid-1', resourceVersion: '1', creationTimestamp: '' },
      spec: {},
      status: {
        conditions: [{ type: 'Ready', status: readyStatus, reason: '', message: '' }],
        allocatable: {},
        capacity: {},
      },
    };
  }

  it('returns "Ready" when Ready condition is True', () => {
    expect(getNodeStatus(makeNode('True'))).toBe('Ready');
  });

  it('returns "NotReady" when Ready condition is False', () => {
    expect(getNodeStatus(makeNode('False'))).toBe('NotReady');
  });

  it('returns "Unknown" when no conditions', () => {
    const node: K8sNode = {
      apiVersion: 'v1',
      kind: 'Node',
      metadata: { name: 'node-1', uid: 'uid-1', resourceVersion: '1', creationTimestamp: '' },
      spec: {},
      status: { conditions: [], allocatable: {}, capacity: {} },
    };
    expect(getNodeStatus(node)).toBe('Unknown');
  });
});

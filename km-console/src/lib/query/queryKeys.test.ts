import { queryKeys } from '@/lib/query/queryKeys';

describe('queryKeys', () => {
  describe('clusters', () => {
    it('has correct base "all" key', () => {
      expect(queryKeys.clusters.all).toEqual(['clusters']);
    });

    it('lists() builds list key from all', () => {
      expect(queryKeys.clusters.lists()).toEqual(['clusters', 'list']);
    });

    it('list() appends filters to lists()', () => {
      const filters = { page: 0, size: 10, status: 'CONNECTED' };
      expect(queryKeys.clusters.list(filters)).toEqual(['clusters', 'list', filters]);
    });

    it('details() builds detail key from all', () => {
      expect(queryKeys.clusters.details()).toEqual(['clusters', 'detail']);
    });

    it('detail() appends clusterId to details()', () => {
      expect(queryKeys.clusters.detail('cluster-1')).toEqual(['clusters', 'detail', 'cluster-1']);
    });

    it('health() appends "health" to detail()', () => {
      expect(queryKeys.clusters.health('cluster-1')).toEqual([
        'clusters',
        'detail',
        'cluster-1',
        'health',
      ]);
    });

    it('nodes() appends "nodes" to detail()', () => {
      expect(queryKeys.clusters.nodes('cluster-1')).toEqual([
        'clusters',
        'detail',
        'cluster-1',
        'nodes',
      ]);
    });

    it('summary() builds summary key', () => {
      expect(queryKeys.clusters.summary()).toEqual(['clusters', 'summary']);
    });

    it('different clusterIds produce different keys', () => {
      expect(queryKeys.clusters.detail('a')).not.toEqual(queryKeys.clusters.detail('b'));
    });
  });

  describe('resources', () => {
    it('all() returns base resource key with clusterId', () => {
      expect(queryKeys.resources.all('c1')).toEqual(['resources', 'c1']);
    });

    it('byKind() appends kind', () => {
      expect(queryKeys.resources.byKind('c1', 'Pod')).toEqual(['resources', 'c1', 'Pod']);
    });

    it('list() appends namespace and filters', () => {
      expect(queryKeys.resources.list('c1', 'Pod', 'default')).toEqual([
        'resources',
        'c1',
        'Pod',
        'default',
        undefined,
      ]);
    });

    it('detail() appends namespace and name', () => {
      expect(queryKeys.resources.detail('c1', 'Pod', 'default', 'my-pod')).toEqual([
        'resources',
        'c1',
        'Pod',
        'default',
        'my-pod',
      ]);
    });
  });

  describe('user', () => {
    it('current is a static key', () => {
      expect(queryKeys.user.current).toEqual(['user', 'current']);
    });

    it('permissions() includes scope', () => {
      expect(queryKeys.user.permissions('cluster:c1')).toEqual([
        'user',
        'permissions',
        'cluster:c1',
      ]);
    });
  });

  describe('workspaces', () => {
    it('all is correct', () => {
      expect(queryKeys.workspaces.all).toEqual(['workspaces']);
    });

    it('members() appends workspaceId then "members"', () => {
      expect(queryKeys.workspaces.members('ws-1')).toEqual([
        'workspaces',
        'detail',
        'ws-1',
        'members',
      ]);
    });
  });

  describe('monitoring', () => {
    it('overview() includes clusterId', () => {
      expect(queryKeys.monitoring.overview('c1')).toEqual(['monitoring', 'overview', 'c1']);
    });

    it('query() includes clusterId, metric, and start', () => {
      expect(queryKeys.monitoring.query('c1', 'cpu', '2024-01-01')).toEqual([
        'monitoring',
        'query',
        'c1',
        'cpu',
        '2024-01-01',
      ]);
    });
  });

  describe('edge', () => {
    it('node() builds correctly', () => {
      expect(queryKeys.edge.node('node-1')).toEqual(['edge', 'nodes', 'node-1']);
    });

    it('device() builds correctly', () => {
      expect(queryKeys.edge.device('dev-1')).toEqual(['edge', 'devices', 'dev-1']);
    });
  });
});

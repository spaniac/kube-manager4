import { useClusterStore } from '@/stores/clusterStore';

describe('clusterStore', () => {
  beforeEach(() => {
    useClusterStore.setState({
      currentClusterId: null,
      currentNamespace: 'default',
      recentClusters: [],
    });
  });

  describe('initial state', () => {
    it('has null currentClusterId', () => {
      expect(useClusterStore.getState().currentClusterId).toBeNull();
    });

    it('has "default" currentNamespace', () => {
      expect(useClusterStore.getState().currentNamespace).toBe('default');
    });

    it('has empty recentClusters', () => {
      expect(useClusterStore.getState().recentClusters).toEqual([]);
    });
  });

  describe('setCluster', () => {
    it('sets currentClusterId', () => {
      useClusterStore.getState().setCluster('cluster-1');
      expect(useClusterStore.getState().currentClusterId).toBe('cluster-1');
    });

    it('resets currentNamespace to "default"', () => {
      useClusterStore.setState({ currentNamespace: 'kube-system' });
      useClusterStore.getState().setCluster('cluster-1');
      expect(useClusterStore.getState().currentNamespace).toBe('default');
    });

    it('adds clusterId to the front of recentClusters', () => {
      useClusterStore.getState().setCluster('cluster-1');
      expect(useClusterStore.getState().recentClusters[0]).toBe('cluster-1');
    });

    it('deduplicates recentClusters — moves existing entry to front', () => {
      useClusterStore.getState().setCluster('cluster-1');
      useClusterStore.getState().setCluster('cluster-2');
      useClusterStore.getState().setCluster('cluster-1');
      const { recentClusters } = useClusterStore.getState();
      expect(recentClusters).toEqual(['cluster-1', 'cluster-2']);
    });

    it('keeps recentClusters at most 5 entries', () => {
      for (let i = 1; i <= 6; i++) {
        useClusterStore.getState().setCluster(`cluster-${i}`);
      }
      expect(useClusterStore.getState().recentClusters.length).toBe(5);
    });

    it('most recently set cluster is first in recentClusters', () => {
      useClusterStore.getState().setCluster('a');
      useClusterStore.getState().setCluster('b');
      useClusterStore.getState().setCluster('c');
      expect(useClusterStore.getState().recentClusters[0]).toBe('c');
    });
  });

  describe('setNamespace', () => {
    it('updates currentNamespace', () => {
      useClusterStore.getState().setNamespace('kube-system');
      expect(useClusterStore.getState().currentNamespace).toBe('kube-system');
    });
  });

  describe('clearCluster', () => {
    it('resets currentClusterId to null', () => {
      useClusterStore.getState().setCluster('cluster-1');
      useClusterStore.getState().clearCluster();
      expect(useClusterStore.getState().currentClusterId).toBeNull();
    });

    it('resets currentNamespace to "default"', () => {
      useClusterStore.getState().setNamespace('kube-system');
      useClusterStore.getState().clearCluster();
      expect(useClusterStore.getState().currentNamespace).toBe('default');
    });
  });
});

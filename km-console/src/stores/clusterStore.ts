import { create } from 'zustand';
import { persist } from 'zustand/middleware';

type ClusterStore = {
  currentClusterId: string | null;
  currentNamespace: string;
  recentClusters: string[];

  setCluster: (clusterId: string) => void;
  setNamespace: (namespace: string) => void;
  clearCluster: () => void;
};

export const useClusterStore = create<ClusterStore>()(
  persist(
    (set, get) => ({
      currentClusterId: null,
      currentNamespace: 'default',
      recentClusters: [],

      setCluster: (clusterId) => {
        const recent = get().recentClusters.filter((id) => id !== clusterId);
        set({
          currentClusterId: clusterId,
          currentNamespace: 'default',
          recentClusters: [clusterId, ...recent].slice(0, 5),
        });
      },

      setNamespace: (namespace) => set({ currentNamespace: namespace }),

      clearCluster: () =>
        set({
          currentClusterId: null,
          currentNamespace: 'default',
        }),
    }),
    {
      name: 'km-cluster-context',
      partialize: (state) => ({
        currentClusterId: state.currentClusterId,
        currentNamespace: state.currentNamespace,
        recentClusters: state.recentClusters,
      }),
    },
  ),
);

import { create } from 'zustand';
import { persist } from 'zustand/middleware';

type UiStore = {
  sidebarCollapsed: boolean;
  theme: 'light' | 'dark' | 'system';
  bottomPanelHeight: number;
  bottomPanelVisible: boolean;

  toggleSidebar: () => void;
  setTheme: (theme: 'light' | 'dark' | 'system') => void;
  setBottomPanelHeight: (height: number) => void;
  toggleBottomPanel: () => void;
};

export const useUiStore = create<UiStore>()(
  persist(
    (set) => ({
      sidebarCollapsed: false,
      theme: 'system',
      bottomPanelHeight: 300,
      bottomPanelVisible: false,

      toggleSidebar: () => set((s) => ({ sidebarCollapsed: !s.sidebarCollapsed })),
      setTheme: (theme) => set({ theme }),
      setBottomPanelHeight: (height) => set({ bottomPanelHeight: height }),
      toggleBottomPanel: () => set((s) => ({ bottomPanelVisible: !s.bottomPanelVisible })),
    }),
    { name: 'km-ui-settings' },
  ),
);

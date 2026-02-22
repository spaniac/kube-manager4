import { useUiStore } from '@/stores/uiStore';

describe('uiStore', () => {
  beforeEach(() => {
    useUiStore.setState({
      sidebarCollapsed: false,
      theme: 'system',
      bottomPanelHeight: 300,
      bottomPanelVisible: false,
    });
  });

  describe('initial state', () => {
    it('sidebarCollapsed defaults to false', () => {
      expect(useUiStore.getState().sidebarCollapsed).toBe(false);
    });

    it('theme defaults to "system"', () => {
      expect(useUiStore.getState().theme).toBe('system');
    });

    it('bottomPanelHeight defaults to 300', () => {
      expect(useUiStore.getState().bottomPanelHeight).toBe(300);
    });

    it('bottomPanelVisible defaults to false', () => {
      expect(useUiStore.getState().bottomPanelVisible).toBe(false);
    });
  });

  describe('toggleSidebar', () => {
    it('toggles sidebarCollapsed from false to true', () => {
      useUiStore.getState().toggleSidebar();
      expect(useUiStore.getState().sidebarCollapsed).toBe(true);
    });

    it('toggles sidebarCollapsed back to false on second call', () => {
      useUiStore.getState().toggleSidebar();
      useUiStore.getState().toggleSidebar();
      expect(useUiStore.getState().sidebarCollapsed).toBe(false);
    });
  });

  describe('setTheme', () => {
    it('sets theme to "light"', () => {
      useUiStore.getState().setTheme('light');
      expect(useUiStore.getState().theme).toBe('light');
    });

    it('sets theme to "dark"', () => {
      useUiStore.getState().setTheme('dark');
      expect(useUiStore.getState().theme).toBe('dark');
    });
  });

  describe('setBottomPanelHeight', () => {
    it('updates bottomPanelHeight', () => {
      useUiStore.getState().setBottomPanelHeight(500);
      expect(useUiStore.getState().bottomPanelHeight).toBe(500);
    });
  });

  describe('toggleBottomPanel', () => {
    it('toggles bottomPanelVisible from false to true', () => {
      useUiStore.getState().toggleBottomPanel();
      expect(useUiStore.getState().bottomPanelVisible).toBe(true);
    });

    it('toggles bottomPanelVisible back to false on second call', () => {
      useUiStore.getState().toggleBottomPanel();
      useUiStore.getState().toggleBottomPanel();
      expect(useUiStore.getState().bottomPanelVisible).toBe(false);
    });
  });
});

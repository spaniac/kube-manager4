import { useTerminalStore } from '@/stores/terminalStore';

type TerminalSession = {
  id: string;
  clusterId: string;
  namespace: string;
  podName: string;
  containerName: string;
  title: string;
};

function makeSession(id: string, overrides: Partial<TerminalSession> = {}): TerminalSession {
  return {
    id,
    clusterId: 'cluster-1',
    namespace: 'default',
    podName: `pod-${id}`,
    containerName: 'app',
    title: `Terminal ${id}`,
    ...overrides,
  };
}

describe('terminalStore', () => {
  beforeEach(() => {
    useTerminalStore.setState({ sessions: [], activeSessionId: null });
  });

  describe('initial state', () => {
    it('sessions is empty', () => {
      expect(useTerminalStore.getState().sessions).toEqual([]);
    });

    it('activeSessionId is null', () => {
      expect(useTerminalStore.getState().activeSessionId).toBeNull();
    });
  });

  describe('addSession', () => {
    it('adds a session to the list', () => {
      const session = makeSession('s1');
      useTerminalStore.getState().addSession(session);
      expect(useTerminalStore.getState().sessions).toHaveLength(1);
      expect(useTerminalStore.getState().sessions[0]).toEqual(session);
    });

    it('sets the added session as active', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      expect(useTerminalStore.getState().activeSessionId).toBe('s1');
    });

    it('adding multiple sessions sets the last one as active', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().addSession(makeSession('s2'));
      expect(useTerminalStore.getState().activeSessionId).toBe('s2');
      expect(useTerminalStore.getState().sessions).toHaveLength(2);
    });
  });

  describe('removeSession', () => {
    it('removes the specified session', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().addSession(makeSession('s2'));
      useTerminalStore.getState().removeSession('s1');
      expect(useTerminalStore.getState().sessions.find((s) => s.id === 's1')).toBeUndefined();
    });

    it('falls back activeSessionId to first remaining when active is removed', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().addSession(makeSession('s2'));
      useTerminalStore.getState().addSession(makeSession('s3'));
      useTerminalStore.getState().setActiveSession('s2');
      useTerminalStore.getState().removeSession('s2');
      // First remaining session after filter
      const remaining = useTerminalStore.getState().sessions;
      expect(useTerminalStore.getState().activeSessionId).toBe(remaining[0]?.id ?? null);
    });

    it('sets activeSessionId to null when last session is removed', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().removeSession('s1');
      expect(useTerminalStore.getState().activeSessionId).toBeNull();
    });

    it('keeps current activeSessionId when a non-active session is removed', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().addSession(makeSession('s2'));
      useTerminalStore.getState().setActiveSession('s2');
      useTerminalStore.getState().removeSession('s1');
      expect(useTerminalStore.getState().activeSessionId).toBe('s2');
    });
  });

  describe('setActiveSession', () => {
    it('sets the specified session as active', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().addSession(makeSession('s2'));
      useTerminalStore.getState().setActiveSession('s1');
      expect(useTerminalStore.getState().activeSessionId).toBe('s1');
    });
  });

  describe('clearSessions', () => {
    it('removes all sessions', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().addSession(makeSession('s2'));
      useTerminalStore.getState().clearSessions();
      expect(useTerminalStore.getState().sessions).toEqual([]);
    });

    it('sets activeSessionId to null', () => {
      useTerminalStore.getState().addSession(makeSession('s1'));
      useTerminalStore.getState().clearSessions();
      expect(useTerminalStore.getState().activeSessionId).toBeNull();
    });
  });
});

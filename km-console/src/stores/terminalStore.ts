import { create } from 'zustand';

type TerminalSession = {
  id: string;
  clusterId: string;
  namespace: string;
  podName: string;
  containerName: string;
  title: string;
};

type TerminalStore = {
  sessions: TerminalSession[];
  activeSessionId: string | null;

  addSession: (session: TerminalSession) => void;
  removeSession: (sessionId: string) => void;
  setActiveSession: (sessionId: string) => void;
  clearSessions: () => void;
};

export const useTerminalStore = create<TerminalStore>()((set, get) => ({
  sessions: [],
  activeSessionId: null,

  addSession: (session) => {
    set((s) => ({
      sessions: [...s.sessions, session],
      activeSessionId: session.id,
    }));
  },

  removeSession: (sessionId) => {
    const current = get();
    const filtered = current.sessions.filter((s) => s.id !== sessionId);
    set({
      sessions: filtered,
      activeSessionId:
        current.activeSessionId === sessionId
          ? (filtered[0]?.id ?? null)
          : current.activeSessionId,
    });
  },

  setActiveSession: (sessionId) => set({ activeSessionId: sessionId }),

  clearSessions: () => set({ sessions: [], activeSessionId: null }),
}));

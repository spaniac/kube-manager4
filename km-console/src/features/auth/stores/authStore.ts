import { create } from 'zustand';
import type { User } from '../types/auth';

type AuthStore = {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;

  setUser: (user: User) => void;
  setTokens: (accessToken: string, refreshToken: string) => void;
  setLoading: (loading: boolean) => void;
  logout: () => void;
};

export const useAuthStore = create<AuthStore>()((set) => ({
  user: null,
  isAuthenticated: !!localStorage.getItem('km-access-token'),
  isLoading: false,

  setUser: (user) => set({ user, isAuthenticated: true, isLoading: false }),

  setTokens: (accessToken, refreshToken) => {
    localStorage.setItem('km-access-token', accessToken);
    localStorage.setItem('km-refresh-token', refreshToken);
    set({ isAuthenticated: true });
  },

  setLoading: (isLoading) => set({ isLoading }),

  logout: () => {
    localStorage.removeItem('km-access-token');
    localStorage.removeItem('km-refresh-token');
    set({ user: null, isAuthenticated: false, isLoading: false });
    window.location.href = '/login';
  },
}));

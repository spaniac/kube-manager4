import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query/queryKeys';
import { authApi } from '../api/authApi';
import { useAuthStore } from '../stores/authStore';

export function useAuth() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const setUser = useAuthStore((s) => s.setUser);
  const setLoading = useAuthStore((s) => s.setLoading);
  const logout = useAuthStore((s) => s.logout);

  const {
    data: user,
    isLoading,
    error,
  } = useQuery({
    queryKey: queryKeys.user.current,
    queryFn: authApi.getCurrentUser,
    enabled: isAuthenticated,
    retry: false,
  });

  useEffect(() => {
    setLoading(isLoading);
  }, [isLoading, setLoading]);

  useEffect(() => {
    if (user) {
      setUser(user);
    }
  }, [user, setUser]);

  useEffect(() => {
    if (error) {
      logout();
    }
  }, [error, logout]);

  return {
    user,
    isAuthenticated,
    isLoading,
    logout,
  };
}

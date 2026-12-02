'use client';

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useQueryClient } from '@tanstack/react-query';

import { authApi } from '@/lib/api/auth';
import type { AuthUser, Role } from '@/types';

interface AuthState {
  user: AuthUser | null;
  /** True until the boot-time /me call has resolved one way or the other. */
  loading: boolean;
  signIn: (username: string, password: string) => Promise<AuthUser>;
  signOut: (to?: string) => Promise<void>;
  /** Whether the signed-in user holds one of these roles. Cosmetic: the backend enforces access. */
  hasRole: (...roles: Role[]) => boolean;
  mustChangePassword: boolean;
}

const AuthContext = createContext<AuthState | null>(null);

/**
 * Holds the signed-in user for the session.
 *
 * <p>Nothing is persisted to localStorage: the httpOnly cookie is the session and the user is
 * recovered from `/auth/me` on boot, so a role cached in the browser can never outlive the
 * server's view of it.
 */
export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [loading, setLoading] = useState(true);
  const router = useRouter();
  const queryClient = useQueryClient();

  useEffect(() => {
    let active = true;
    authApi
      .me()
      .then((me) => active && setUser(me))
      .catch(() => active && setUser(null))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, []);

  const signIn = useCallback(async (username: string, password: string) => {
    const signedIn = await authApi.login(username, password);
    setUser(signedIn);
    return signedIn;
  }, []);

  const signOut = useCallback(
    async (to = '/login') => {
      try {
        await authApi.logout();
      } finally {
        setUser(null);
        // Without this the next person on this browser briefly sees the previous user's data.
        queryClient.clear();
        router.replace(to);
      }
    },
    [queryClient, router],
  );

  const value = useMemo<AuthState>(
    () => ({
      user,
      loading,
      signIn,
      signOut,
      hasRole: (...roles) => (user ? roles.includes(user.role) : false),
      mustChangePassword: user?.mustChangePassword === true,
    }),
    [user, loading, signIn, signOut],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider');
  return context;
}

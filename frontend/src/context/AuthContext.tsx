'use client';

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useQueryClient } from '@tanstack/react-query';

import { authApi } from '@/lib/api/auth';
import type { AuthUser, Role, ViewAs } from '@/types';

interface AuthState {
  /** The person signed in, always with their real role. */
  user: AuthUser | null;
  /** True until the boot-time /me call has resolved one way or the other. */
  loading: boolean;
  signIn: (username: string, password: string) => Promise<AuthUser>;
  signOut: (to?: string) => Promise<void>;
  changePassword: (currentPassword: string, newPassword: string) => Promise<AuthUser>;
  /** Re-reads /auth/me, e.g. after the level a System Administrator views as changed. */
  refreshUser: () => Promise<AuthUser | null>;
  /** Whether the effective role is one of these. Cosmetic: the backend enforces access. */
  hasRole: (...roles: Role[]) => boolean;
  mustChangePassword: boolean;
  /** The level a System Administrator is viewing as, or null. */
  viewAs: ViewAs | null;
  /** The role the screens should follow: the viewed level's while viewing as one. */
  effectiveRole: Role | undefined;
  /** The real role is System Administrator, whatever level is being viewed. */
  isSystemAdmin: boolean;
}

const AuthContext = createContext<AuthState | null>(null);

/**
 * Holds the signed-in user for the session.
 *
 * <p>Nothing is persisted to localStorage: the httpOnly cookie is the session and the user is
 * recovered from `/auth/me` on boot, so a role cached in the browser can never outlive the
 * server's view of it. The same holds for "view as": the choice is an httpOnly cookie, and
 * `/auth/me` reports it.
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

  const changePassword = useCallback(async (currentPassword: string, newPassword: string) => {
    const updated = await authApi.changePassword(currentPassword, newPassword);
    setUser(updated);
    return updated;
  }, []);

  const refreshUser = useCallback(async () => {
    try {
      const me = await authApi.me();
      setUser(me);
      return me;
    } catch {
      setUser(null);
      return null;
    }
  }, []);

  const value = useMemo<AuthState>(() => {
    const viewAs = user?.viewAs ?? null;
    const effectiveRole = viewAs?.effectiveRole ?? user?.role;
    return {
      user,
      loading,
      signIn,
      signOut,
      changePassword,
      refreshUser,
      hasRole: (...roles) => (effectiveRole ? roles.includes(effectiveRole) : false),
      mustChangePassword: user?.mustChangePassword === true,
      viewAs,
      effectiveRole,
      isSystemAdmin: user?.role === 'SYSTEM_ADMIN',
    };
  }, [user, loading, signIn, signOut, changePassword, refreshUser]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider');
  return context;
}

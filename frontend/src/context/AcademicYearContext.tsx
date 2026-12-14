'use client';

import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';

import { useAuth } from '@/context/AuthContext';
import { queryKeys } from '@/hooks/rq/keys';
import { setAcademicYear } from '@/lib/api/client';
import { adminAcademicApi } from '@/lib/api/adminCurriculum';
import type { AcademicYear } from '@/types/admin';

interface AcademicYearState {
  /** The current year and earlier ones, newest first. Planned years are never offered. */
  years: AcademicYear[];
  /** The year every screen works in: the chosen one, else the current one. */
  year: AcademicYear | undefined;
  yearId: string | undefined;
  /** True while an earlier, closed year is selected. */
  isPast: boolean;
  selectYear: (id: string) => void;
}

const AcademicYearContext = createContext<AcademicYearState | null>(null);

const storageKey = (userId: string) => `cimis.academicYear.${userId}`;

function remembered(userId: string | undefined): string | null {
  if (!userId || typeof window === 'undefined') return null;
  return window.localStorage.getItem(storageKey(userId));
}

/**
 * The academic year chosen in the header. Every request carries it (`X-Academic-Year`), so the
 * school screens, dashboards and pickers all follow it. The choice is remembered per user on
 * this browser; a remembered year that is no longer offered falls back to the current one.
 */
export function AcademicYearProvider({ children }: { children: React.ReactNode }) {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const userId = user?.id;
  // This session's explicit choice, tied to the user who made it.
  const [choice, setChoice] = useState<{ userId: string; yearId: string } | null>(null);

  const years = useQuery({
    queryKey: queryKeys.academicYears,
    queryFn: adminAcademicApi.selectableYears,
    enabled: Boolean(user) && !user?.mustChangePassword,
    staleTime: 5 * 60_000,
  });

  const list = useMemo(() => years.data ?? [], [years.data]);
  const current = list.find((y) => y.status === 'CURRENT') ?? list[0];
  const wantedId = choice && choice.userId === userId ? choice.yearId : remembered(userId);
  const year = list.find((y) => y.id === wantedId) ?? current;
  const headerId = year && year.id !== current?.id ? year.id : null;

  // The request header is plain module state: set it before any child fetches in this render.
  setAcademicYear(headerId);

  // When the year changes, everything on screen belongs to another year: refetch it all.
  const applied = useRef<string | null>(null);
  useEffect(() => {
    if (applied.current === headerId) return;
    applied.current = headerId;
    void queryClient.resetQueries({ predicate: (q) => q.queryKey[0] !== queryKeys.academicYears[0] });
  }, [headerId, queryClient]);

  const selectYear = useCallback(
    (id: string) => {
      if (!userId) return;
      setChoice({ userId, yearId: id });
      if (id === current?.id) window.localStorage.removeItem(storageKey(userId));
      else window.localStorage.setItem(storageKey(userId), id);
    },
    [current?.id, userId],
  );

  const value = useMemo<AcademicYearState>(
    () => ({ years: list, year, yearId: year?.id, isPast: year?.status === 'CLOSED', selectYear }),
    [list, year, selectYear],
  );

  return <AcademicYearContext.Provider value={value}>{children}</AcademicYearContext.Provider>;
}

export function useAcademicYear(): AcademicYearState {
  const ctx = useContext(AcademicYearContext);
  if (!ctx) throw new Error('useAcademicYear must be used inside AcademicYearProvider');
  return ctx;
}

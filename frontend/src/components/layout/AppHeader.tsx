'use client';

import { LogOut, User } from 'lucide-react';

import { Badge, Button } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { LevelSwitcher } from './LevelSwitcher';
import { YearSwitcher } from './YearSwitcher';

/**
 * Where the user's scope sits: school for school staff, sector or district for administrators,
 * and the viewed unit while a System Administrator views the system as a level.
 */
function scopeLine(user: ReturnType<typeof useAuth>['user']): string {
  if (!user) return 'CIMIS';
  if (user.viewAs) return user.viewAs.orgName;
  if (user.role === 'SYSTEM_ADMIN') return 'System administration';
  if (user.schoolName) return [user.schoolName, user.districtName].filter(Boolean).join(' · ');
  if (user.sectorName) return `${user.sectorName} sector · ${user.districtName ?? ''}`;
  if (user.districtName) return `${user.districtName} district`;
  return 'National';
}

export function AppHeader() {
  const { user, viewAs, signOut } = useAuth();

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between gap-3 border-b border-slate-200 bg-white px-4 text-slate-900 sm:px-6">
      <div className="min-w-0">
        <p className="truncate text-sm font-semibold">{scopeLine(user)}</p>
        <p className="truncate text-xs text-slate-500">Curriculum Implementation MIS</p>
      </div>

      <div className="flex shrink-0 items-center gap-2">
        <YearSwitcher />
        <LevelSwitcher />
        {/* The role decides what the user can do, so it is always visible: the viewed one if any. */}
        <Badge tone="brand">{viewAs?.effectiveRoleLabel ?? user?.roleLabel ?? '—'}</Badge>
        <span className="hidden items-center gap-1.5 px-2 text-sm text-slate-600 sm:flex">
          <User className="h-4 w-4 shrink-0" aria-hidden />
          {user?.fullName}
        </span>
        <Button variant="ghost" size="icon" onClick={() => void signOut()} aria-label="Sign out">
          <LogOut className="h-4 w-4" aria-hidden />
        </Button>
      </div>
    </header>
  );
}

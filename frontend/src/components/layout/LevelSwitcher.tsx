'use client';

import { useState } from 'react';
import { ChevronDown, Layers } from 'lucide-react';
import { toast } from 'sonner';

import { EMPTY_PATH, OrgCascade, chosenUnit, type OrgPath } from '@/components/admin/OrgCascade';
import { Button, Popover, PopoverContent, PopoverTrigger } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { useEndViewAs, useStartViewAs } from '@/hooks/rq/useViewAs';
import { errorMessage } from '@/lib/api/client';
import { cn } from '@/lib/utils';
import type { OrgLevel } from '@/types';

const LEVELS: { level: OrgLevel; label: string; role: string }[] = [
  { level: 'NATIONAL', label: 'National', role: 'National Administrator' },
  { level: 'DISTRICT', label: 'District', role: 'District Administrator' },
  { level: 'SECTOR', label: 'Sector', role: 'Sector Administrator' },
  { level: 'SCHOOL', label: 'School', role: 'Head Teacher / DOS' },
];

/**
 * Lets a System Administrator see and act as a National, District, Sector or School user.
 *
 * <p>Shown by the real role only. The choice lives in an httpOnly cookie the backend sets and
 * checks on every request, so the menu, the dashboards and what the API allows all follow it.
 */
export function LevelSwitcher() {
  const { isSystemAdmin, viewAs } = useAuth();
  const [open, setOpen] = useState(false);
  const [level, setLevel] = useState<OrgLevel>(viewAs?.level ?? 'NATIONAL');
  const [path, setPath] = useState<OrgPath>(EMPTY_PATH);
  const start = useStartViewAs();
  const end = useEndViewAs();

  if (!isSystemAdmin) return null;

  const orgId = level === 'NATIONAL' ? null : chosenUnit(level, path) || null;
  const ready = level === 'NATIONAL' || Boolean(orgId);

  const apply = async () => {
    try {
      const result = await start.mutateAsync({ level, orgId });
      toast.success(`Viewing as ${result.effectiveRoleLabel} · ${result.orgName}`);
      setOpen(false);
    } catch (e) {
      toast.error(errorMessage(e, 'Could not switch level'));
    }
  };

  const exit = async () => {
    try {
      await end.mutateAsync();
      toast.success('Back to System Administrator');
      setOpen(false);
    } catch (e) {
      toast.error(errorMessage(e, 'Could not switch back'));
    }
  };

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger asChild>
        <Button variant="outline" size="sm" aria-label="Switch level">
          <Layers className="h-4 w-4" aria-hidden />
          <span className="hidden sm:inline">
            {viewAs ? LEVELS.find((l) => l.level === viewAs.level)?.label : 'Switch level'}
          </span>
          <ChevronDown className="h-3.5 w-3.5" aria-hidden />
        </Button>
      </PopoverTrigger>
      <PopoverContent className="w-80 space-y-4 p-4">
        <div>
          <p className="text-sm font-semibold text-slate-900">View the system as</p>
          <p className="text-xs text-slate-500">You act with that level&rsquo;s role. Every action is recorded under your own account.</p>
        </div>

        <div className="grid grid-cols-2 gap-2" role="radiogroup" aria-label="Level">
          {LEVELS.map((l) => (
            <button
              key={l.level}
              type="button"
              role="radio"
              aria-checked={level === l.level}
              onClick={() => setLevel(l.level)}
              className={cn(
                'min-h-11 rounded-md border px-3 py-2 text-left text-sm transition-colors',
                'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand',
                level === l.level
                  ? 'border-brand bg-brand-light text-brand'
                  : 'border-slate-200 text-slate-700 hover:bg-slate-50',
              )}
            >
              <span className="block font-medium">{l.label}</span>
              <span className="block text-[11px] text-slate-500">{l.role}</span>
            </button>
          ))}
        </div>

        {level !== 'NATIONAL' ? (
          <OrgCascade depth={level} value={path} onChange={setPath} idPrefix="view-as" />
        ) : null}

        <div className="flex flex-col gap-2">
          <Button onClick={() => void apply()} disabled={!ready} loading={start.isPending}>
            View as {LEVELS.find((l) => l.level === level)?.label.toLowerCase()}
          </Button>
          {viewAs ? (
            <Button variant="outline" onClick={() => void exit()} loading={end.isPending}>
              Exit to System Administrator
            </Button>
          ) : null}
        </div>
      </PopoverContent>
    </Popover>
  );
}

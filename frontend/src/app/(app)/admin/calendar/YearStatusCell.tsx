'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import { Badge, Button, ConfirmDialog } from '@/components/ui';
import { useOpenYear } from '@/hooks/rq/useAdminCurriculum';
import { errorMessage } from '@/lib/api/client';
import type { AcademicYear, YearStatus } from '@/types/admin';

const LABEL: Record<YearStatus, string> = { PLANNED: 'Planned', CURRENT: 'Current', CLOSED: 'Closed' };
const TONE = { PLANNED: 'info', CURRENT: 'brand', CLOSED: 'neutral' } as const;

/**
 * Where a year is in its life, and the action that moves it on. Opening a year makes it the one
 * every user works in and closes the previous one; users can still go back to closed years.
 */
export function YearStatusCell({ year, current }: { year: AcademicYear; current: AcademicYear | undefined }) {
  const openYear = useOpenYear();
  const [confirming, setConfirming] = useState(false);

  const run = async () => {
    try {
      await openYear.mutateAsync(year.id);
      toast.success(`${year.name} is now the current year`);
      setConfirming(false);
    } catch (e) {
      toast.error(errorMessage(e, 'Could not open the year'));
    }
  };

  return (
    // Inside a selectable row: acting here must not also select the row.
    <div className="flex flex-wrap items-center gap-2" onClick={(e) => e.stopPropagation()}>
      <Badge tone={TONE[year.status]}>{LABEL[year.status]}</Badge>
      {year.status !== 'CURRENT' && year.active ? (
        <Button size="sm" variant="ghost" onClick={() => setConfirming(true)}>
          Open as current year
        </Button>
      ) : null}
      <ConfirmDialog
        open={confirming}
        onOpenChange={setConfirming}
        title={`Open ${year.name} as the current year?`}
        consequence={`Every user starts working in ${year.name}.${current ? ` ${current.name} becomes a closed year; users can still go back to it.` : ''}`}
        detail="Add its terms first, and remind schools to copy last year's classes and staff."
        confirmLabel={`Open ${year.name}`}
        pending={openYear.isPending}
        onConfirm={() => void run()}
      />
    </div>
  );
}

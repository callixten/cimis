'use client';

import { useEffect } from 'react';

import { Select } from '@/components/ui';
import { useSchoolLookups } from '@/hooks/rq/useSchool';

/**
 * The academic year a school screen shows. Starts on the current year as soon as the lookups
 * arrive, so a screen never asks for "no year".
 */
export function YearSelect({ value, onChange }: { value: string | undefined; onChange: (yearId: string) => void }) {
  const lookups = useSchoolLookups();

  useEffect(() => {
    if (!value && lookups.data?.currentYearId) onChange(lookups.data.currentYearId);
  }, [value, lookups.data, onChange]);

  return (
    <div className="w-44">
      <Select
        aria-label="Academic year"
        value={value}
        onValueChange={onChange}
        placeholder="Academic year"
        options={(lookups.data?.years ?? []).map((y) => ({ value: y.id, label: y.name }))}
      />
    </div>
  );
}

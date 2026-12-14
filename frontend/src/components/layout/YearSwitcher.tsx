'use client';

import { useState } from 'react';
import { CalendarDays, Check, ChevronDown } from 'lucide-react';
import { toast } from 'sonner';

import { Badge, Button, Popover, PopoverContent, PopoverTrigger } from '@/components/ui';
import { useAcademicYear } from '@/context/AcademicYearContext';
import { cn } from '@/lib/utils';

/**
 * The academic year every screen works in, for every role. It offers the current year and
 * earlier ones; a year an administrator is still preparing never appears, so nobody works ahead.
 */
export function YearSwitcher() {
  const { years, year, isPast, selectYear } = useAcademicYear();
  const [open, setOpen] = useState(false);

  if (!year) return null;

  const choose = (id: string, name: string) => {
    setOpen(false);
    if (id === year.id) return;
    selectYear(id);
    toast.success(`Working in ${name}`);
  };

  return (
    <div className="flex items-center gap-2">
      {isPast ? (
        <Badge tone="warning" className="hidden md:inline-flex">
          Past year
        </Badge>
      ) : null}
      <Popover open={open} onOpenChange={setOpen}>
        <PopoverTrigger asChild>
          <Button variant="outline" size="sm" aria-label={`Academic year ${year.name}. Switch year`}>
            <CalendarDays className="h-4 w-4" aria-hidden />
            <span>{year.name}</span>
            <ChevronDown className="h-3.5 w-3.5" aria-hidden />
          </Button>
        </PopoverTrigger>
        <PopoverContent className="w-64 space-y-3 p-4">
          <div>
            <p className="text-sm font-semibold text-slate-900">Academic year</p>
            <p className="text-xs text-slate-500">
              Everything you see and record belongs to this year. You can go back to earlier years.
            </p>
          </div>
          <ul className="space-y-1" role="listbox" aria-label="Academic years">
            {years.map((y) => (
              <li key={y.id}>
                <button
                  type="button"
                  role="option"
                  aria-selected={y.id === year.id}
                  onClick={() => choose(y.id, y.name)}
                  className={cn(
                    'flex min-h-11 w-full items-center justify-between gap-2 rounded-md border px-3 py-2 text-left text-sm transition-colors',
                    'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand',
                    y.id === year.id
                      ? 'border-brand bg-brand-light text-brand'
                      : 'border-slate-200 text-slate-700 hover:bg-slate-50',
                  )}
                >
                  <span className="flex items-center gap-2 font-medium">
                    {y.id === year.id ? <Check className="h-4 w-4" aria-hidden /> : null}
                    {y.name}
                  </span>
                  <span className="text-[11px] text-slate-500">{y.status === 'CURRENT' ? 'Current' : 'Closed'}</span>
                </button>
              </li>
            ))}
          </ul>
        </PopoverContent>
      </Popover>
    </div>
  );
}

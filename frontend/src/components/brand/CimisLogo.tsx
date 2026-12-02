import { GraduationCap } from 'lucide-react';

import { cn } from '@/lib/utils';

/** The CIMIS wordmark: a mark in the brand navy and the name, optionally with its long form. */
export function CimisLogo({ tagline = false, className }: { tagline?: boolean; className?: string }) {
  return (
    <div className={cn('flex items-center gap-2.5', className)}>
      <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-brand text-white">
        <GraduationCap className="h-5 w-5" aria-hidden />
      </span>
      <span className="leading-tight">
        <span className="block text-base font-extrabold tracking-tight text-slate-900">CIMIS</span>
        {tagline ? (
          <span className="block text-xs text-slate-500">Curriculum Implementation MIS</span>
        ) : (
          <span className="block text-[11px] font-medium uppercase tracking-wide text-slate-400">Rwanda</span>
        )}
      </span>
    </div>
  );
}

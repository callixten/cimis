import { ChevronRight } from 'lucide-react';

import { cn } from '@/lib/utils';

/**
 * A single figure with its label.
 *
 * <p>`tone` is for figures that ask something of the reader - arrears owed, a loan overdue -
 * not for decoration. Colouring everything means colouring nothing.
 *
 * <p>`onClick` makes the whole tile a button, for a figure that can show what it is the sum of.
 * A chevron appears with it: some tiles on a screen open something and some do not, and the
 * difference has to be visible rather than found by clicking. A button rather than a link
 * because these open a dialog - the reader is asking about the figure in front of them, not
 * leaving the page - which is also the pattern the cycle tiles use.
 */
export function Stat({
  label,
  value,
  hint,
  tone = 'default',
  onClick,
  className,
}: {
  label: string;
  value: string;
  hint?: string;
  tone?: 'default' | 'warning' | 'danger' | 'success';
  onClick?: () => void;
  className?: string;
}) {
  const valueTone = {
    default: 'text-slate-900',
    warning: 'text-amber-600',
    danger: 'text-danger',
    success: 'text-green-700',
  }[tone];

  const surface = 'rounded-lg border border-slate-200 bg-white p-4';

  const body = (
    <>
      <p className="flex items-center gap-1 text-xs font-medium uppercase tracking-wide text-slate-500">
        {label}
        {onClick ? (
          <ChevronRight
            className="h-3.5 w-3.5 shrink-0 text-slate-400 transition-transform group-hover:translate-x-0.5"
            aria-hidden
          />
        ) : null}
      </p>
      <p className={cn('mt-1 text-xl font-semibold tabular-nums sm:text-2xl', valueTone)}>{value}</p>
      {hint ? <p className="mt-0.5 text-xs text-slate-500">{hint}</p> : null}
    </>
  );

  if (!onClick) {
    return <div className={cn(surface, className)}>{body}</div>;
  }

  return (
    <button
      type="button"
      onClick={onClick}
      // `w-full text-left` undoes the button defaults, so a tile does not reflow on becoming one.
      className={cn(
        surface,
        'group w-full text-left transition-colors hover:border-brand/40 hover:bg-brand-light/40',
        'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand',
        className,
      )}
    >
      {body}
    </button>
  );
}

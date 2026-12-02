import { cn } from '@/lib/utils';

/**
 * A horizontal progress bar: syllabus coverage, term elapsed, preparation.
 *
 * <p>The tone carries the forecast status, not the size of the number - a topic at 100 % is green
 * (the PDF mockup drew completed topics red, which reads as an alarm and was not kept).
 */
export function Progress({
  value,
  tone = 'brand',
  marker,
  className,
  label,
}: {
  /** 0-100. */
  value: number;
  tone?: 'brand' | 'success' | 'warning' | 'danger' | 'neutral';
  /** Optional 0-100 tick, e.g. where the term's elapsed time sits against coverage. */
  marker?: number;
  className?: string;
  /** Accessible name; the visible label is the caller's. */
  label?: string;
}) {
  const fill = {
    brand: 'bg-brand',
    success: 'bg-success',
    warning: 'bg-warning',
    danger: 'bg-danger',
    neutral: 'bg-slate-400',
  }[tone];
  const clamped = Math.max(0, Math.min(100, value));

  return (
    <div
      role="progressbar"
      aria-valuemin={0}
      aria-valuemax={100}
      aria-valuenow={Math.round(clamped)}
      aria-label={label}
      className={cn('relative h-2 w-full overflow-hidden rounded-full bg-slate-100', className)}
    >
      <div className={cn('h-full rounded-full transition-all', fill)} style={{ width: `${clamped}%` }} />
      {marker !== undefined ? (
        <div
          aria-hidden
          className="absolute inset-y-0 w-0.5 bg-slate-700/70"
          style={{ left: `${Math.max(0, Math.min(100, marker))}%` }}
        />
      ) : null}
    </div>
  );
}

import { cva, type VariantProps } from 'class-variance-authority';

import { cn } from '@/lib/utils';

const badgeVariants = cva(
  'inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium whitespace-nowrap',
  {
    variants: {
      tone: {
        neutral: 'bg-slate-100 text-slate-700',
        success: 'bg-green-100 text-green-800',
        warning: 'bg-amber-100 text-amber-800',
        danger: 'bg-red-100 text-red-800',
        info: 'bg-blue-100 text-blue-800',
        brand: 'bg-brand-light text-brand',
      },
    },
    defaultVariants: { tone: 'neutral' },
  },
);

export type BadgeTone = NonNullable<VariantProps<typeof badgeVariants>['tone']>;

export function Badge({
  tone,
  className,
  children,
}: VariantProps<typeof badgeVariants> & { className?: string; children: React.ReactNode }) {
  return <span className={cn(badgeVariants({ tone }), className)}>{children}</span>;
}

/**
 * Maps a domain status to a colour.
 *
 * <p>One place, so the same status never appears green on one screen and grey on another. Anything
 * that asks a teacher or head teacher to act is amber or red.
 */
export function statusTone(status: string | null | undefined): BadgeTone {
  switch (status) {
    case 'ON_TRACK':
    case 'COMPLETED':
    case 'VALIDATED':
    case 'FINAL':
    case 'SUCCESS':
      return 'success';
    case 'IN_PROGRESS':
    case 'INFO':
      return 'info';
    case 'SUBMITTED':
    case 'DRAFT':
      return 'brand';
    case 'AT_RISK':
    case 'WARNING':
      return 'warning';
    case 'BEHIND':
    case 'REJECTED':
    case 'URGENT':
      return 'danger';
    default:
      return 'neutral';
  }
}

import * as React from 'react';

import { cn } from '@/lib/utils';

/**
 * A table that scrolls inside its own container.
 *
 * <p>The overflow wrapper is not optional on a phone-first application: a wide table must
 * scroll itself rather than making the whole page scroll sideways.
 */
export function TableWrapper({ className, children }: { className?: string; children: React.ReactNode }) {
  return (
    <div className={cn('w-full overflow-x-auto', className)}>
      <table className="w-full min-w-full border-collapse text-sm">{children}</table>
    </div>
  );
}

export function Th({
  className,
  numeric,
  ...props
}: React.ThHTMLAttributes<HTMLTableCellElement> & { numeric?: boolean }) {
  return (
    <th
      scope="col"
      className={cn(
        'border-b border-slate-200 bg-slate-50 px-3 py-2.5 text-left text-xs font-semibold ' +
          'uppercase tracking-wide text-slate-600 whitespace-nowrap',
        numeric && 'text-right',
        className,
      )}
      {...props}
    />
  );
}

export function Td({
  className,
  numeric,
  ...props
}: React.TdHTMLAttributes<HTMLTableCellElement> & { numeric?: boolean }) {
  return (
    <td
      className={cn(
        'border-b border-slate-100 px-3 py-2.5 text-slate-700',
        // Tabular numerals so digits line up down a column of figures.
        numeric && 'text-right tabular-nums',
        className,
      )}
      {...props}
    />
  );
}

export function Tr({ className, ...props }: React.HTMLAttributes<HTMLTableRowElement>) {
  return <tr className={cn('hover:bg-slate-50', className)} {...props} />;
}

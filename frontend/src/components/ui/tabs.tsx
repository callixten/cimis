'use client';

import { cn } from '@/lib/utils';

export interface TabItem<T extends string> {
  id: T;
  label: string;
  /** A count worth showing beside the label, e.g. how many records await validation. */
  badge?: number;
}

/**
 * A row of tabs: underline on the one you are looking at, nothing else.
 *
 * <p>Switching a view rather than navigating, so these are buttons and the page keeps its own
 * state — a tab is not a place, and putting one in the URL would add a back-button trail through
 * something the reader thinks of as one screen.
 *
 * <p>`min-h-11` is the 44px tap target the rest of the application keeps to; tabs are small
 * targets by nature and are usually the first thing to fall below it.
 */
export function Tabs<T extends string>({
  tabs,
  active,
  onChange,
  className,
}: {
  tabs: TabItem<T>[];
  active: T;
  onChange: (id: T) => void;
  className?: string;
}) {
  return (
    <div
      role="tablist"
      aria-orientation="horizontal"
      className={cn('flex gap-1 overflow-x-auto border-b border-slate-200 px-1', className)}
    >
      {tabs.map((tab) => {
        const selected = tab.id === active;
        return (
          <button
            key={tab.id}
            type="button"
            role="tab"
            aria-selected={selected}
            onClick={() => onChange(tab.id)}
            className={cn(
              'relative min-h-11 whitespace-nowrap px-3 text-sm font-medium transition-colors',
              'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand',
              selected ? 'text-brand' : 'text-slate-500 hover:text-slate-800',
            )}
          >
            {tab.label}
            {tab.badge ? (
              <span className="ml-2 rounded-full bg-amber-100 px-1.5 py-0.5 text-xs font-semibold text-amber-800">
                {tab.badge}
              </span>
            ) : null}
            {selected ? (
              <span aria-hidden className="absolute inset-x-0 -bottom-px h-0.5 rounded bg-brand" />
            ) : null}
          </button>
        );
      })}
    </div>
  );
}

'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { MoreHorizontal } from 'lucide-react';

import { useAuth } from '@/context/AuthContext';
import { cn } from '@/lib/utils';
import { isCurrent, navItemsFor } from './nav-items';

/** Thumb-reachable navigation for phones: the primary destinations, the rest behind More. */
export function BottomNav() {
  const pathname = usePathname();
  const { effectiveRole, isSystemAdmin } = useAuth();
  const items = navItemsFor(effectiveRole, isSystemAdmin);
  const primary = items.filter((item) => item.primary);
  const overflow = items.filter((item) => !item.primary);
  const overflowActive = overflow.some((item) => isCurrent(item, pathname));

  return (
    <nav
      className="fixed inset-x-0 bottom-0 z-40 border-t border-slate-200 bg-white lg:hidden"
      style={{ paddingBottom: 'env(safe-area-inset-bottom)' }}
      aria-label="Main"
    >
      <ul
        className="grid"
        style={{ gridTemplateColumns: `repeat(${primary.length + (overflow.length ? 1 : 0)}, minmax(0, 1fr))` }}
      >
        {primary.map((item) => {
          const active = isCurrent(item, pathname);
          const Icon = item.icon;
          return (
            <li key={item.href}>
              <Link
                href={item.href}
                aria-current={active ? 'page' : undefined}
                className={cn(
                  'flex h-14 flex-col items-center justify-center gap-0.5 text-[10px] font-medium',
                  active ? 'text-brand' : 'text-slate-500',
                )}
              >
                <Icon className="h-5 w-5" aria-hidden />
                {item.short}
              </Link>
            </li>
          );
        })}
        {overflow.length ? (
          <li>
            <Link
              href="/more"
              aria-current={overflowActive ? 'page' : undefined}
              className={cn(
                'flex h-14 flex-col items-center justify-center gap-0.5 text-[10px] font-medium',
                overflowActive ? 'text-brand' : 'text-slate-500',
              )}
            >
              <MoreHorizontal className="h-5 w-5" aria-hidden />
              More
            </Link>
          </li>
        ) : null}
      </ul>
    </nav>
  );
}

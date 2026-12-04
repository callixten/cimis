'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';

import { CimisLogo } from '@/components/brand/CimisLogo';
import { useAuth } from '@/context/AuthContext';
import { useUnreadCount } from '@/hooks/rq/useNotifications';
import { cn } from '@/lib/utils';
import { NAV_SECTIONS, isCurrent, navItemsFor } from './nav-items';

/** Persistent sidebar from `lg` up (Ikimina's layout). On smaller screens the bottom bar takes over. */
export function AppSidebar() {
  const pathname = usePathname();
  const { user, effectiveRole, isSystemAdmin } = useAuth();
  const items = navItemsFor(effectiveRole, isSystemAdmin);
  const unread = useUnreadCount(Boolean(user)).data ?? 0;

  return (
    <aside className="hidden w-60 shrink-0 border-r border-slate-200 bg-white lg:block">
      <div className="flex h-16 items-center border-b border-slate-200 px-5">
        <CimisLogo />
      </div>

      <nav className="p-3" aria-label="Main">
        {NAV_SECTIONS.map((section) => {
          const sectionItems = items.filter((item) => item.section === section.key);
          if (sectionItems.length === 0) return null;
          return (
            <div key={section.key} className="mb-3">
              {section.key !== 'overview' ? (
                <p className="px-3 pb-1 pt-2 text-[11px] font-semibold uppercase tracking-wide text-slate-400">
                  {section.label}
                </p>
              ) : null}
              <ul className="space-y-1">
                {sectionItems.map((item) => {
                  const active = isCurrent(item, pathname);
                  const Icon = item.icon;
                  return (
                    <li key={item.href}>
                      <Link
                        href={item.href}
                        aria-current={active ? 'page' : undefined}
                        className={cn(
                          'flex min-h-11 items-center gap-3 rounded-md px-3 py-2.5 text-sm font-medium transition-colors',
                          active
                            ? 'bg-brand-light text-brand'
                            : 'text-slate-700 hover:bg-slate-50 hover:text-slate-900',
                        )}
                      >
                        <Icon className="h-4 w-4 shrink-0" aria-hidden />
                        <span className="flex-1">{item.label}</span>
                        {item.unreadBadge && unread > 0 ? (
                          <span className="rounded-full bg-danger px-1.5 py-0.5 text-[11px] font-semibold text-white">
                            {unread}
                          </span>
                        ) : null}
                      </Link>
                    </li>
                  );
                })}
              </ul>
            </div>
          );
        })}
      </nav>
    </aside>
  );
}

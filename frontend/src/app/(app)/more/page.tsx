'use client';

import Link from 'next/link';

import { navItemsFor } from '@/components/layout/nav-items';
import { PageHeader } from '@/components/layout/PageHeader';
import { Card } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';

/** The phone's overflow: every destination not in the bottom bar. */
export default function MorePage() {
  const { effectiveRole, isSystemAdmin } = useAuth();
  const items = navItemsFor(effectiveRole, isSystemAdmin).filter((item) => !item.primary);

  return (
    <div className="space-y-4">
      <PageHeader title="More" />
      <Card>
        <ul className="divide-y divide-slate-100">
          {items.map((item) => {
            const Icon = item.icon;
            return (
              <li key={item.href}>
                <Link href={item.href} className="flex min-h-12 items-center gap-3 px-4 text-sm font-medium text-slate-800 hover:bg-slate-50">
                  <Icon className="h-4 w-4 text-slate-500" aria-hidden />
                  {item.label}
                </Link>
              </li>
            );
          })}
        </ul>
      </Card>
    </div>
  );
}

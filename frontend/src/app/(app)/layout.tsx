'use client';

import { useEffect } from 'react';
import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { ArrowLeft } from 'lucide-react';

import { AppHeader } from '@/components/layout/AppHeader';
import { AppSidebar } from '@/components/layout/AppSidebar';
import { BottomNav } from '@/components/layout/BottomNav';
import { ViewAsBanner } from '@/components/layout/ViewAsBanner';
import { Spinner } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';

/**
 * The authenticated shell (Ikimina's): sidebar from `lg`, sticky header, bottom bar on phones.
 *
 * <p>The auth check here is the weakest of three by design: proxy.ts redirects before any
 * JavaScript ships, the backend refuses every request without a valid token, and this only
 * decides what to paint while `/auth/me` is in flight.
 */
export default function AppLayout({ children }: { children: React.ReactNode }) {
  const { user, loading, mustChangePassword } = useAuth();
  const router = useRouter();
  const pathname = usePathname();

  useEffect(() => {
    if (loading) return;
    if (!user) router.replace('/login');
    // A new or reset account holds a temporary password; the backend refuses everything else.
    else if (mustChangePassword) router.replace('/change-password');
  }, [loading, user, mustChangePassword, router]);

  if (loading) {
    return (
      <div className="flex min-h-dvh items-center justify-center">
        <Spinner label="Loading…" />
      </div>
    );
  }
  if (!user || mustChangePassword) return null;

  return (
    <div className="flex min-h-dvh">
      <AppSidebar />
      <div className="flex min-w-0 flex-1 flex-col">
        <AppHeader />
        <ViewAsBanner />
        {/* Bottom padding clears the fixed phone nav bar. */}
        <main className="flex-1 p-4 pb-20 sm:p-6 lg:pb-6">
          {pathname !== '/dashboard' ? (
            <Link
              href="/dashboard"
              className="-ml-2 mb-3 inline-flex items-center gap-1.5 rounded-md px-2 py-1 text-sm font-medium text-slate-600 hover:bg-slate-100 hover:text-slate-900 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand"
            >
              <ArrowLeft className="h-4 w-4" aria-hidden />
              Back to dashboard
            </Link>
          ) : null}
          {children}
        </main>
      </div>
      <BottomNav />
    </div>
  );
}

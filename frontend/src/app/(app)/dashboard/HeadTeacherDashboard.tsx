'use client';

import Link from 'next/link';
import { ShieldCheck } from 'lucide-react';

import { NAV_ITEMS } from '@/components/layout/nav-items';
import { Button, Card, CardContent, CardDescription, CardHeader, CardTitle, Stat } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { useUnreadCount } from '@/hooks/rq/useNotifications';
import { useSchoolSummary } from '@/hooks/rq/useSchool';
import { usePendingRecords } from '@/hooks/rq/useTeachingRecords';

const SCHOOL_SCREENS = NAV_ITEMS.filter((item) => item.href.startsWith('/school/'));

/**
 * Head Teacher / DOS: lessons to validate, the school at a glance and the screens that run it.
 * School-wide progress by class, subject and teacher is the next dashboard to build.
 */
export function HeadTeacherDashboard() {
  const { user, viewAs } = useAuth();
  const pending = usePendingRecords(0);
  const unread = useUnreadCount();
  const summary = useSchoolSummary();
  const count = (n: number | undefined) => (n === undefined ? '…' : String(n));

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-xl font-semibold text-slate-900">{viewAs?.orgName ?? user?.schoolName}</h1>
        <p className="text-sm text-slate-500">Head Teacher / DOS overview</p>
      </div>

      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        <Stat
          label="Lessons awaiting validation"
          value={pending.data ? String(pending.data.totalElements) : '…'}
          hint="Only validated lessons count towards progress"
          tone={pending.data && pending.data.totalElements > 0 ? 'warning' : 'default'}
        />
        <Stat
          label="Courses without a teacher"
          value={count(summary.data?.unassignedCourses)}
          hint="This academic year"
          tone={summary.data && summary.data.unassignedCourses > 0 ? 'warning' : 'default'}
        />
        <Stat label="Unread alerts" value={unread.data !== undefined ? String(unread.data) : '…'} />
        <Stat label="Teachers" value={count(summary.data?.teachers)} />
        <Stat label="Classes this year" value={count(summary.data?.classes)} />
        <Stat label="Students" value={count(summary.data?.students)} />
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Validate teaching records</CardTitle>
          <CardDescription>
            Check what teachers recorded against what was taught. A rejected record goes back to the
            teacher with your reason.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <Button asChild>
            <Link href="/validation">
              <ShieldCheck className="h-4 w-4" aria-hidden />
              Open the validation queue
            </Link>
          </Button>
        </CardContent>
      </Card>

      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        {SCHOOL_SCREENS.map(({ href, label, description, icon: Icon }) => (
          <Link
            key={href}
            href={href}
            className="flex gap-3 rounded-lg border border-slate-200 bg-white p-4 transition-colors hover:border-brand hover:bg-brand-light"
          >
            <Icon className="mt-0.5 h-5 w-5 shrink-0 text-brand" aria-hidden />
            <span>
              <span className="block font-medium text-slate-900">{label}</span>
              <span className="block text-sm text-slate-500">{description}</span>
            </span>
          </Link>
        ))}
      </div>
    </div>
  );
}

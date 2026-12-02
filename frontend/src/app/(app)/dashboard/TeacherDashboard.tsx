'use client';

import Link from 'next/link';

import { AlertItem } from '@/components/alerts/AlertItem';
import { StatusBadge } from '@/components/progress/StatusBadge';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
  Empty,
  ErrorState,
  SkeletonCards,
  Stat,
} from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { useMarkRead } from '@/hooks/rq/useNotifications';
import { useTeacherDashboard } from '@/hooks/rq/useTeacher';
import { errorMessage } from '@/lib/api/client';
import { progressTone, shortDate, weeks } from '@/lib/format';
import { ClassesCard } from './ClassesCard';

/**
 * The teacher's welcome page (proposal 11a).
 *
 * <p>Two percentages that are easy to confuse, kept apart on purpose: <b>term progress</b> is
 * time used, <b>syllabus coverage</b> is validated teaching done. The term bar carries a tick at
 * coverage, so "behind" is visible as the gap between them.
 */
export function TeacherDashboard() {
  const { user } = useAuth();
  const { data, isLoading, isError, error, refetch } = useTeacherDashboard();
  const markRead = useMarkRead();

  if (isLoading) {
    return (
      <div className="space-y-4">
        <SkeletonCards count={1} />
        <SkeletonCards count={4} />
      </div>
    );
  }
  if (isError || !data) {
    return <ErrorState message={errorMessage(error, 'Could not load your dashboard')} onRetry={() => void refetch()} />;
  }

  const firstName = user?.fullName.split(' ').slice(-1)[0] ?? '';

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-xl font-semibold text-slate-900">Muraho, {firstName}</h1>
        <p className="text-sm text-slate-500">
          {user?.schoolName} · {data.termName}, {data.academicYearName}
        </p>
      </div>

      {/* The hero card wears the brand, as in the mockup: dark green, white text, a yellow bar. */}
      <Card className="border-transparent bg-gradient-to-br from-brand to-[#064a35] text-white shadow-md">
        <CardHeader className="pb-2">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <CardDescription className="uppercase tracking-wide text-emerald-100">
              {data.termName} progress
            </CardDescription>
            <StatusBadge status={data.overallStatus} />
          </div>
          <CardTitle className="text-2xl tabular-nums text-white">{data.termElapsedPercent}% of the term used</CardTitle>
          <CardDescription className="text-emerald-100">
            {shortDate(data.termStart)} → {shortDate(data.termEnd)} · {weeks(data.weeksRemaining)} teaching
            weeks remaining
          </CardDescription>
        </CardHeader>
        <CardContent>
          <div className="mb-1 flex justify-between text-xs font-medium text-emerald-50">
            <span>Week {data.currentWeek}</span>
            <span>Week {data.totalWeeks}</span>
          </div>
          <div
            role="progressbar"
            aria-label="Term elapsed"
            aria-valuemin={0}
            aria-valuemax={100}
            aria-valuenow={data.termElapsedPercent}
            className="relative h-2.5 w-full overflow-hidden rounded-full bg-white/20"
          >
            <div className="h-full rounded-full bg-yellow-400" style={{ width: `${data.termElapsedPercent}%` }} />
            <div
              aria-hidden
              className="absolute inset-y-0 w-1 rounded bg-white"
              style={{ left: `${Math.min(data.syllabusCoveragePercent, 99)}%` }}
            />
          </div>
          <p className="mt-2 text-xs text-emerald-100">
            The white tick marks syllabus coverage ({data.syllabusCoveragePercent}%). Coverage behind the
            yellow bar means teaching is behind the calendar.
          </p>
        </CardContent>
      </Card>

      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <Stat label="Term progress" value={`${data.termElapsedPercent}%`} hint={`Week ${data.currentWeek} of ${data.totalWeeks}`} />
        <Stat
          label="Topics completed"
          value={`${data.topicsCompleted}/${data.topicsTotal}`}
          hint={`${data.topicsInProgress} in progress`}
        />
        <Stat
          label="Syllabus coverage"
          value={`${data.syllabusCoveragePercent}%`}
          hint={`${data.completedPeriods} of ${data.plannedPeriods} periods · ${data.pendingPeriods} awaiting validation`}
          tone={progressTone(data.overallStatus)}
        />
        <Stat
          label="Pending alerts"
          value={String(data.unreadAlerts)}
          hint="Action needed"
          tone={data.unreadAlerts > 0 ? 'danger' : 'default'}
        />
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <ClassesCard assignments={data.assignments} />

        <Card>
          <CardHeader className="flex-row items-center justify-between">
            <CardTitle>Recent alerts</CardTitle>
            <Link href="/notifications" className="text-sm font-medium text-brand hover:underline">
              View all
            </Link>
          </CardHeader>
          <CardContent className="space-y-2">
            {data.recentAlerts.length === 0 ? (
              <Empty title="No alerts" hint="You will be told here when a topic falls behind." />
            ) : (
              data.recentAlerts.map((alert) => (
                <AlertItem
                  key={alert.id}
                  alert={alert}
                  compact
                  onOpen={(a) => !a.read && markRead.mutate(a.id)}
                />
              ))
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

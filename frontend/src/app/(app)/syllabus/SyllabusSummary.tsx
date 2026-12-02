import { StatusBadge } from '@/components/progress/StatusBadge';
import { Card, CardContent, Progress } from '@/components/ui';
import { progressTone, shortDate, weeks } from '@/lib/format';
import { cn } from '@/lib/utils';
import type { SyllabusProgress } from '@/types';

/**
 * The summary over the topic list, and the forecast behind its status - written out so a teacher
 * can redo the arithmetic (proposal 9.2).
 */
export function SyllabusSummary({ data }: { data: SyllabusProgress }) {
  const s = data.summary;
  const f = s.forecast;
  const tone = progressTone(f.status);

  return (
    <Card>
      <CardContent className="pt-4 sm:pt-5">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div className="min-w-0">
            <h2 className="text-base font-semibold text-slate-900">
              {s.subjectName} — {s.gradeName} ({s.classGroupName})
            </h2>
            <p className="text-sm text-slate-500">
              {weeks(s.weeksCovered)} of {weeks(s.plannedWeeks)} weeks covered · {s.topicsCompleted}/{s.topicsTotal}{' '}
              topics complete · {data.termName}
            </p>
          </div>
          <div className="text-right">
            <p
              className={cn(
                'text-3xl font-bold tabular-nums',
                tone === 'success' ? 'text-green-700' : tone === 'warning' ? 'text-amber-600' : 'text-danger',
              )}
            >
              {s.percent}%
            </p>
            <StatusBadge status={f.status} />
          </div>
        </div>

        <Progress className="mt-3" value={s.percent} tone={tone} label="Syllabus coverage" />

        <dl className="mt-4 grid grid-cols-2 gap-3 text-sm sm:grid-cols-4">
          <Figure label="Remaining" value={`${f.remainingPeriods} periods`} />
          <Figure label="Recent pace" value={`${f.averagePeriodsPerWeek} / week`} />
          <Figure
            label="Weeks needed"
            value={f.weeksNeeded !== null ? weeks(f.weeksNeeded) : '—'}
            hint={`${weeks(f.teachingWeeksRemaining)} left in term`}
          />
          <Figure
            label="Forecast finish"
            value={f.forecastCompletionDate ? shortDate(f.forecastCompletionDate) : '—'}
            hint={`Term ends ${shortDate(f.deadline)}`}
          />
        </dl>
        {s.pendingPeriods > 0 ? (
          <p className="mt-3 text-xs text-slate-500">
            {s.pendingPeriods} period{s.pendingPeriods === 1 ? '' : 's'} recorded and awaiting validation —
            not counted yet.
          </p>
        ) : null}
      </CardContent>
    </Card>
  );
}

function Figure({ label, value, hint }: { label: string; value: string; hint?: string }) {
  return (
    <div>
      <dt className="text-xs font-medium uppercase tracking-wide text-slate-500">{label}</dt>
      <dd className="mt-0.5 font-semibold text-slate-900 tabular-nums">{value}</dd>
      {hint ? <dd className="text-xs text-slate-500">{hint}</dd> : null}
    </div>
  );
}

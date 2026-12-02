'use client';

import { PageHeader } from '@/components/layout/PageHeader';
import { StatusBadge } from '@/components/progress/StatusBadge';
import { Badge, Card, Empty, ErrorState, SkeletonTable } from '@/components/ui';
import { useSchedule } from '@/hooks/rq/useTeacher';
import { errorMessage } from '@/lib/api/client';
import { LEVEL_BAND_LABEL, dayDate } from '@/lib/format';
import { cn } from '@/lib/utils';
import type { ScheduleItem } from '@/types';

/** "This week", "In 5 days", or how late the topic is against its planned start. */
function when(item: ScheduleItem): { label: string; tone: 'danger' | 'warning' | 'success' | 'neutral' } {
  const days = item.daysUntil;
  if (days === null) return { label: 'Next term', tone: 'neutral' };
  if (days < -4) return { label: `Planned ${-days} days ago`, tone: 'danger' };
  if (days <= 4) return { label: 'This week', tone: 'warning' };
  return { label: `In ${days} days`, tone: 'success' };
}

/**
 * Schedule & Upcoming Topics (proposal 11c): unfinished topics placed in the teaching week the
 * syllabus plan gives them. A topic whose week has passed stays here until it is finished.
 */
export default function SchedulePage() {
  const { data, isLoading, isError, error, refetch } = useSchedule();

  return (
    <div className="space-y-4">
      <PageHeader title="Schedule & upcoming topics" description="Unfinished topics for the rest of this term, by planned week" />
      {isLoading ? (
        <SkeletonTable rows={5} columns={2} />
      ) : isError || !data ? (
        <ErrorState message={errorMessage(error)} onRetry={() => void refetch()} />
      ) : data.length === 0 ? (
        <Empty title="Every topic for this term is complete" />
      ) : (
        <ul className="space-y-3">
          {data.map((item) => {
            const w = when(item);
            return (
              <li key={`${item.assignmentId}-${item.topicId}`}>
                <Card
                  className={cn(
                    'flex items-center gap-4 border-l-4 p-4',
                    w.tone === 'danger' ? 'border-l-danger' : w.tone === 'warning' ? 'border-l-warning' : 'border-l-success',
                  )}
                >
                  <div className="flex h-14 w-14 shrink-0 flex-col items-center justify-center rounded-md bg-brand-light text-brand">
                    <span className="text-[10px] font-semibold uppercase">Wk</span>
                    <span className="text-xl font-bold tabular-nums">{item.teachingWeek}</span>
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="font-semibold text-slate-900">{item.topicTitle}</p>
                    <p className="text-sm text-slate-500">
                      {item.subjectName} · {item.classGroupName} · {LEVEL_BAND_LABEL[item.levelBand]}
                    </p>
                    <p className="text-xs text-slate-400">Planned start {dayDate(item.plannedStart)}</p>
                  </div>
                  <div className="flex shrink-0 flex-col items-end gap-1">
                    <Badge tone={w.tone}>{w.label}</Badge>
                    <StatusBadge status={item.topicStatus} />
                  </div>
                </Card>
              </li>
            );
          })}
        </ul>
      )}
    </div>
  );
}

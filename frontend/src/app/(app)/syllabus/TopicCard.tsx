import { StatusBadge } from '@/components/progress/StatusBadge';
import { Progress } from '@/components/ui';
import { weeks } from '@/lib/format';
import { cn } from '@/lib/utils';
import type { TopicProgress } from '@/types';

const RAIL = {
  COMPLETED: 'border-l-success',
  IN_PROGRESS: 'border-l-warning',
  NOT_STARTED: 'border-l-slate-200',
} as const;

/** One topic: status, planned vs covered weeks, and its own coverage bar. */
export function TopicCard({ topic }: { topic: TopicProgress }) {
  return (
    <div
      className={cn(
        'rounded-lg border border-l-4 border-slate-200 bg-white p-4 shadow-sm',
        RAIL[topic.status],
        topic.status === 'NOT_STARTED' && 'opacity-80',
      )}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <p className="text-xs text-slate-500">
            Unit {topic.unitNo}: {topic.unitTitle}
          </p>
          <h3 className="font-semibold text-slate-900">
            Topic {topic.topicNo}: {topic.title}
          </h3>
          <div className="mt-1 flex flex-wrap items-center gap-2 text-xs text-slate-500">
            <StatusBadge status={topic.status} />
            <span>
              Duration: {weeks(topic.plannedWeeks)} weeks · Weeks covered: {weeks(topic.weeksCovered)}/
              {weeks(topic.plannedWeeks)}
            </span>
            {topic.pendingPeriods > 0 ? (
              <span className="text-brand">+{topic.pendingPeriods} periods awaiting validation</span>
            ) : null}
          </div>
        </div>
        <span className="shrink-0 text-lg font-bold tabular-nums text-slate-700">{topic.percent}%</span>
      </div>
      <Progress
        className="mt-3"
        value={topic.percent}
        tone={topic.status === 'COMPLETED' ? 'success' : topic.status === 'IN_PROGRESS' ? 'warning' : 'neutral'}
        label={topic.title}
      />
    </div>
  );
}

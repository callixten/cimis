'use client';

import { BookOpen, CalendarDays, Users } from 'lucide-react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Badge, Card, CardContent, Empty, ErrorState, Progress, SkeletonCards } from '@/components/ui';
import { useAssessments } from '@/hooks/rq/useTeacher';
import { errorMessage } from '@/lib/api/client';
import { shortDate } from '@/lib/format';
import type { AssessmentKind } from '@/types';

const KIND_TONE: Record<AssessmentKind, 'info' | 'warning' | 'brand' | 'danger'> = {
  FORMATIVE: 'info',
  MID_TERM: 'warning',
  PRACTICAL: 'brand',
  END_OF_TERM: 'danger',
};

/** Assessment Planner (proposal 11e): upcoming assessments this term that concern the teacher. */
export default function AssessmentsPage() {
  const { data, isLoading, isError, error, refetch } = useAssessments();

  return (
    <div className="space-y-4">
      <PageHeader title="Assessment planner" description="Upcoming assessments and evaluation periods this term" />
      {isLoading ? (
        <SkeletonCards count={3} />
      ) : isError || !data ? (
        <ErrorState message={errorMessage(error)} onRetry={() => void refetch()} />
      ) : data.length === 0 ? (
        <Empty title="No upcoming assessments this term" />
      ) : (
        <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
          {data.map((a) => (
            <Card key={a.id}>
              <CardContent className="space-y-3 pt-4 sm:pt-5">
                <div className="flex items-center justify-between gap-2">
                  <Badge tone={KIND_TONE[a.kind]}>{a.kindLabel}</Badge>
                  <span className="text-sm font-semibold tabular-nums text-slate-700">{a.daysLeft}d left</span>
                </div>
                <h3 className="font-semibold text-slate-900">{a.title}</h3>
                <ul className="space-y-1 text-sm text-slate-600">
                  <li className="flex items-center gap-2">
                    <BookOpen className="h-4 w-4 text-slate-400" aria-hidden />
                    {a.subjectName ?? 'All subjects'}
                  </li>
                  <li className="flex items-center gap-2">
                    <Users className="h-4 w-4 text-slate-400" aria-hidden />
                    {a.classGroupName ?? 'All classes'}
                  </li>
                  <li className="flex items-center gap-2">
                    <CalendarDays className="h-4 w-4 text-slate-400" aria-hidden />
                    {shortDate(a.scheduledOn)}
                  </li>
                </ul>
                <div>
                  <div className="mb-1 flex justify-between text-xs text-slate-500">
                    <span>Preparation</span>
                    <span className="tabular-nums">{a.preparationPercent}%</span>
                  </div>
                  <Progress value={a.preparationPercent} tone="warning" label="Preparation" />
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}

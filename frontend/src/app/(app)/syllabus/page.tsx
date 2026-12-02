'use client';

import { Suspense, useMemo } from 'react';
import { usePathname, useRouter, useSearchParams } from 'next/navigation';

import { PageHeader } from '@/components/layout/PageHeader';
import { Empty, ErrorState, SkeletonCards, Tabs } from '@/components/ui';
import { useAssignments, useSyllabus } from '@/hooks/rq/useTeacher';
import { errorMessage } from '@/lib/api/client';
import { LEVEL_BAND_LABEL } from '@/lib/format';
import { cn } from '@/lib/utils';
import type { LevelBand } from '@/types';
import { SyllabusSummary } from './SyllabusSummary';
import { TopicCard } from './TopicCard';

/**
 * Syllabus Tracker (proposal 11b): one class-and-subject at a time, its topics in teaching order.
 * The chosen assignment lives in the URL so the dashboard can link straight to it.
 */
function SyllabusTracker() {
  const router = useRouter();
  const pathname = usePathname();
  const params = useSearchParams();
  const assignments = useAssignments();

  const bands = useMemo(
    () => [...new Set((assignments.data ?? []).map((a) => a.levelBand))] as LevelBand[],
    [assignments.data],
  );
  const chosenId = params.get('assignment');
  const chosen = assignments.data?.find((a) => a.assignmentId === chosenId) ?? assignments.data?.[0];
  const band = chosen?.levelBand;
  const syllabus = useSyllabus(chosen?.assignmentId);

  const choose = (assignmentId: string) =>
    router.replace(`${pathname}?assignment=${assignmentId}`, { scroll: false });

  if (assignments.isLoading) return <SkeletonCards count={3} />;
  if (assignments.isError) {
    return <ErrorState message={errorMessage(assignments.error)} onRetry={() => void assignments.refetch()} />;
  }
  if (!chosen) {
    return <Empty title="No classes assigned" hint="Your head teacher assigns classes and subjects to you." />;
  }

  const inBand = (assignments.data ?? []).filter((a) => a.levelBand === band);

  return (
    <div className="space-y-4">
      <PageHeader title="Syllabus Tracker" description="Coverage of each syllabus from your validated lessons" />

      {bands.length > 1 ? (
        <div className="flex flex-wrap gap-2" role="group" aria-label="Level">
          {bands.map((b) => (
            <button
              key={b}
              type="button"
              onClick={() => choose((assignments.data ?? []).find((a) => a.levelBand === b)!.assignmentId)}
              aria-pressed={b === band}
              className={cn(
                'min-h-9 rounded-md border px-3 text-sm font-medium transition-colors',
                b === band
                  ? 'border-brand bg-brand-light text-brand'
                  : 'border-slate-300 bg-white text-slate-600 hover:bg-slate-50',
              )}
            >
              {LEVEL_BAND_LABEL[b]}
            </button>
          ))}
        </div>
      ) : null}

      <Tabs
        tabs={inBand.map((a) => ({ id: a.assignmentId, label: `${a.subjectName} · ${a.classGroupName}` }))}
        active={chosen.assignmentId}
        onChange={choose}
      />

      {syllabus.isLoading ? (
        <SkeletonCards count={3} />
      ) : syllabus.isError || !syllabus.data ? (
        <ErrorState message={errorMessage(syllabus.error)} onRetry={() => void syllabus.refetch()} />
      ) : (
        <>
          <SyllabusSummary data={syllabus.data} />
          {syllabus.data.topics.length === 0 ? (
            <Empty title="No topics planned for this term" />
          ) : (
            <ul className="space-y-3">
              {syllabus.data.topics.map((topic) => (
                <li key={topic.topicId}>
                  <TopicCard topic={topic} />
                </li>
              ))}
            </ul>
          )}
        </>
      )}
    </div>
  );
}

export default function SyllabusPage() {
  return (
    <Suspense fallback={null}>
      <SyllabusTracker />
    </Suspense>
  );
}

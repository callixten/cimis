'use client';

import { useState } from 'react';
import { Plus } from 'lucide-react';

import { Button, Card, CardContent, CardDescription, CardHeader, CardTitle, Empty, ErrorState, Skeleton } from '@/components/ui';
import { useSyllabusTree } from '@/hooks/rq/useAdminCurriculum';
import { errorMessage } from '@/lib/api/client';
import type { Unit } from '@/types/admin';
import { BulkLessonsDialog } from './BulkLessonsDialog';
import { TreeDialog, type TreeEdit } from './LessonDialogs';
import { UnitSection } from './UnitSection';

const nextNo = (numbers: number[]) => (numbers.length === 0 ? 1 : Math.max(...numbers) + 1);

/**
 * The units of one subject in one grade, each with its lessons and their learning outcomes. A
 * lesson with teaching records is deactivated rather than removed, so those records keep their
 * meaning; lessons can be added one at a time or several at once.
 */
export function UnitsAndLessons({ syllabusId }: { syllabusId: string }) {
  const tree = useSyllabusTree(syllabusId);
  const [edit, setEdit] = useState<TreeEdit | null>(null);
  const [bulkUnit, setBulkUnit] = useState<Unit | null>(null);

  if (tree.isLoading) return <Skeleton className="h-48 w-full" />;
  if (tree.isError) {
    return <ErrorState message={errorMessage(tree.error, 'Could not load the units')} onRetry={() => void tree.refetch()} />;
  }
  if (!tree.data) return null;
  const { syllabus, units } = tree.data;
  const planned = units
    .filter((u) => u.unit.active)
    .reduce((sum, u) => sum + u.topics.filter((t) => t.topic.active).reduce((s, t) => s + t.topic.plannedPeriods, 0), 0);
  const weeks = syllabus.periodsPerWeek > 0 ? Math.round((planned / syllabus.periodsPerWeek) * 10) / 10 : 0;

  return (
    <Card>
      <CardHeader className="flex flex-row flex-wrap items-start justify-between gap-2">
        <div>
          <CardTitle>
            {syllabus.gradeName} {syllabus.subjectName}
            {syllabus.combinationCode ? ` · ${syllabus.combinationCode}` : ''}: units and lessons
          </CardTitle>
          <CardDescription>
            {syllabus.periodsPerWeek} periods a week · {planned} periods planned across active lessons (about {weeks}{' '}
            teaching weeks)
          </CardDescription>
        </div>
        <Button
          size="sm"
          onClick={() =>
            setEdit({ kind: 'units', row: null, parentId: syllabus.id, next: nextNo(units.map((u) => u.unit.unitNo)) })
          }
        >
          <Plus className="h-4 w-4" aria-hidden />
          Add unit
        </Button>
      </CardHeader>
      <CardContent className="space-y-3">
        {units.length === 0 ? (
          <Empty title="No units yet" hint="Add the first unit, then its lessons." />
        ) : (
          units.map((u) => (
            <UnitSection
              key={u.unit.id}
              unit={u.unit}
              topics={u.topics}
              onEdit={setEdit}
              onAddLesson={() =>
                setEdit({
                  kind: 'topics',
                  row: null,
                  parentId: u.unit.id,
                  next: nextNo(u.topics.map((t) => t.topic.topicNo)),
                })
              }
              onAddSeveral={() => setBulkUnit(u.unit)}
              nextOutcome={(outcomes) => nextNo(outcomes.map((o) => o.seqNo))}
            />
          ))
        )}
      </CardContent>
      <TreeDialog edit={edit} onClose={() => setEdit(null)} />
      <BulkLessonsDialog
        unit={bulkUnit}
        firstNo={nextNo(units.find((u) => u.unit.id === bulkUnit?.id)?.topics.map((t) => t.topic.topicNo) ?? [])}
        onClose={() => setBulkUnit(null)}
      />
    </Card>
  );
}

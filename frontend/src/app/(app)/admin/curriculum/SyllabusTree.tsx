'use client';

import { useState } from 'react';
import { Pencil, Plus } from 'lucide-react';

import { ActiveBadge, ActiveToggle } from '@/components/admin/ActiveToggle';
import { Badge, Button, Card, CardContent, CardDescription, CardHeader, CardTitle, Empty, ErrorState, Skeleton } from '@/components/ui';
import { useSetCurriculumActive, useSyllabusTree } from '@/hooks/rq/useAdminCurriculum';
import { errorMessage } from '@/lib/api/client';
import { cn } from '@/lib/utils';
import { TreeDialog, type TreeEdit } from './TreeDialogs';

function RowActions({
  label,
  active,
  onEdit,
  onToggle,
  onAdd,
  addLabel,
}: {
  label: string;
  active: boolean;
  onEdit: () => void;
  onToggle: (active: boolean) => Promise<unknown>;
  onAdd?: () => void;
  addLabel?: string;
}) {
  return (
    <div className="flex shrink-0 flex-wrap items-center gap-1">
      {!active ? <ActiveBadge active={false} /> : null}
      {onAdd ? (
        <Button size="sm" variant="ghost" onClick={onAdd}>
          <Plus className="h-3.5 w-3.5" aria-hidden />
          {addLabel}
        </Button>
      ) : null}
      <Button size="icon" variant="ghost" onClick={onEdit} aria-label={`Edit ${label}`}>
        <Pencil className="h-3.5 w-3.5" aria-hidden />
      </Button>
      <ActiveToggle active={active} name={label} onToggle={onToggle} />
    </div>
  );
}

/**
 * Units, their topics, and each topic's learning outcomes. A topic with teaching records is
 * deactivated rather than removed, so the records it explains keep their meaning.
 */
export function SyllabusTree({ syllabusId }: { syllabusId: string }) {
  const tree = useSyllabusTree(syllabusId);
  const toggle = useSetCurriculumActive();
  const [edit, setEdit] = useState<TreeEdit | null>(null);

  if (tree.isLoading) return <Skeleton className="h-48 w-full" />;
  if (tree.isError) {
    return <ErrorState message={errorMessage(tree.error, 'Could not load the syllabus')} onRetry={() => void tree.refetch()} />;
  }
  if (!tree.data) return null;
  const { syllabus, units } = tree.data;
  const planned = units.reduce(
    (sum, u) => sum + u.topics.filter((t) => t.topic.active).reduce((s, t) => s + t.topic.plannedPeriods, 0),
    0,
  );

  return (
    <Card>
      <CardHeader className="flex flex-row flex-wrap items-start justify-between gap-2">
        <div>
          <CardTitle>
            {syllabus.gradeName} {syllabus.subjectName}
          </CardTitle>
          <CardDescription>
            {syllabus.periodsPerWeek} periods a week · {planned} periods planned across active topics
          </CardDescription>
        </div>
        <Button size="sm" onClick={() => setEdit({ kind: 'units', row: null, parentId: syllabus.id })}>
          <Plus className="h-4 w-4" aria-hidden />
          Add unit
        </Button>
      </CardHeader>
      <CardContent className="space-y-3">
        {units.length === 0 ? <Empty title="No units yet" hint="Add the first unit of this syllabus." /> : null}
        {units.map(({ unit, topics }) => (
          <div key={unit.id} className={cn('rounded-md border border-slate-200', !unit.active && 'opacity-60')}>
            <div className="flex flex-wrap items-start justify-between gap-2 bg-slate-50 px-3 py-2">
              <div className="min-w-0">
                <p className="text-sm font-semibold text-slate-900">
                  Unit {unit.unitNo}: {unit.title}
                </p>
                {unit.keyCompetence ? <p className="text-xs text-slate-500">{unit.keyCompetence}</p> : null}
              </div>
              <RowActions
                label={`Unit ${unit.unitNo}`}
                active={unit.active}
                onEdit={() => setEdit({ kind: 'units', row: unit, parentId: syllabus.id })}
                onToggle={(active) => toggle.mutateAsync({ kind: 'units', id: unit.id, active })}
                onAdd={() => setEdit({ kind: 'topics', row: null, parentId: unit.id })}
                addLabel="Topic"
              />
            </div>
            <ul className="divide-y divide-slate-100">
              {topics.map(({ topic, outcomes }) => (
                <li key={topic.id} className={cn('px-3 py-2', !topic.active && 'opacity-60')}>
                  <div className="flex flex-wrap items-start justify-between gap-2">
                    <div className="min-w-0">
                      <p className="text-sm text-slate-900">
                        {unit.unitNo}.{topic.topicNo} {topic.title}
                      </p>
                      <p className="mt-0.5 flex flex-wrap gap-1 text-xs text-slate-500">
                        <Badge tone="neutral">{topic.plannedPeriods} periods</Badge>
                        <Badge tone="info">Term {topic.plannedTermNo}</Badge>
                      </p>
                    </div>
                    <RowActions
                      label={`Topic ${unit.unitNo}.${topic.topicNo}`}
                      active={topic.active}
                      onEdit={() => setEdit({ kind: 'topics', row: topic, parentId: unit.id })}
                      onToggle={(active) => toggle.mutateAsync({ kind: 'topics', id: topic.id, active })}
                      onAdd={() => setEdit({ kind: 'outcomes', row: null, parentId: topic.id })}
                      addLabel="Outcome"
                    />
                  </div>
                  {outcomes.length > 0 ? (
                    <ol className="mt-2 space-y-1 border-l-2 border-brand-light pl-3">
                      {outcomes.map((o) => (
                        <li key={o.id} className={cn('flex items-start justify-between gap-2 text-xs', !o.active && 'opacity-60')}>
                          <span className="text-slate-700">
                            <span className="font-medium text-slate-500">{o.kind.toLowerCase()}</span> · {o.description}
                          </span>
                          <RowActions
                            label={`Outcome ${o.seqNo}`}
                            active={o.active}
                            onEdit={() => setEdit({ kind: 'outcomes', row: o, parentId: topic.id })}
                            onToggle={(active) => toggle.mutateAsync({ kind: 'outcomes', id: o.id, active })}
                          />
                        </li>
                      ))}
                    </ol>
                  ) : null}
                </li>
              ))}
            </ul>
          </div>
        ))}
      </CardContent>
      <TreeDialog edit={edit} onClose={() => setEdit(null)} />
    </Card>
  );
}

'use client';

import { useState } from 'react';
import { ChevronDown, ChevronRight, ListPlus, Plus } from 'lucide-react';

import { Badge, Button } from '@/components/ui';
import { useSetCurriculumActive } from '@/hooks/rq/useAdminCurriculum';
import { cn } from '@/lib/utils';
import type { Outcome, Topic, Unit } from '@/types/admin';
import type { TreeEdit } from './LessonDialogs';
import { RowActions } from './RowActions';

/** One unit, folded open by default: its lessons in order, each with its learning outcomes. */
export function UnitSection({
  unit,
  topics,
  onEdit,
  onAddLesson,
  onAddSeveral,
  nextOutcome,
}: {
  unit: Unit;
  topics: { topic: Topic; outcomes: Outcome[] }[];
  onEdit: (edit: TreeEdit) => void;
  onAddLesson: () => void;
  onAddSeveral: () => void;
  nextOutcome: (outcomes: Outcome[]) => number;
}) {
  const toggle = useSetCurriculumActive();
  const [open, setOpen] = useState(true);
  const [outcomesOf, setOutcomesOf] = useState<string | null>(null);
  const active = topics.filter((t) => t.topic.active);
  const periods = active.reduce((s, t) => s + t.topic.plannedPeriods, 0);
  const Chevron = open ? ChevronDown : ChevronRight;

  return (
    <div className={cn('rounded-md border border-slate-200', !unit.active && 'opacity-60')}>
      <div className="flex flex-wrap items-start justify-between gap-2 bg-slate-50 px-3 py-2">
        <button
          type="button"
          onClick={() => setOpen(!open)}
          aria-expanded={open}
          className="flex min-w-0 items-start gap-2 text-left focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand"
        >
          <Chevron className="mt-0.5 h-4 w-4 shrink-0 text-slate-500" aria-hidden />
          <span className="min-w-0">
            <span className="block text-sm font-semibold text-slate-900">
              Unit {unit.unitNo}: {unit.title}
            </span>
            <span className="block text-xs text-slate-500">
              {active.length} lesson(s) · {periods} periods
              {unit.keyCompetence ? ` · ${unit.keyCompetence}` : ''}
            </span>
          </span>
        </button>
        <RowActions
          label={`Unit ${unit.unitNo}`}
          active={unit.active}
          onEdit={() => onEdit({ kind: 'units', row: unit, parentId: unit.syllabusId })}
          onToggle={(on) => toggle.mutateAsync({ kind: 'units', id: unit.id, active: on })}
        />
      </div>

      {open ? (
        <>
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
                      <button
                        type="button"
                        className="rounded px-1 text-brand hover:underline focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand"
                        onClick={() => setOutcomesOf(outcomesOf === topic.id ? null : topic.id)}
                        aria-expanded={outcomesOf === topic.id}
                      >
                        {outcomes.length} learning outcome(s)
                      </button>
                    </p>
                  </div>
                  <RowActions
                    label={`Lesson ${unit.unitNo}.${topic.topicNo}`}
                    active={topic.active}
                    onEdit={() => onEdit({ kind: 'topics', row: topic, parentId: unit.id })}
                    onToggle={(on) => toggle.mutateAsync({ kind: 'topics', id: topic.id, active: on })}
                    onAdd={() =>
                      onEdit({ kind: 'outcomes', row: null, parentId: topic.id, next: nextOutcome(outcomes) })
                    }
                    addLabel="Outcome"
                  />
                </div>
                {outcomesOf === topic.id && outcomes.length > 0 ? (
                  <ol className="mt-2 space-y-1 border-l-2 border-brand-light pl-3">
                    {outcomes.map((o) => (
                      <li key={o.id} className={cn('flex items-start justify-between gap-2 text-xs', !o.active && 'opacity-60')}>
                        <span className="text-slate-700">
                          <span className="font-medium text-slate-500">{o.kind.toLowerCase()}</span> · {o.description}
                        </span>
                        <RowActions
                          label={`Outcome ${o.seqNo}`}
                          active={o.active}
                          onEdit={() => onEdit({ kind: 'outcomes', row: o, parentId: topic.id })}
                          onToggle={(on) => toggle.mutateAsync({ kind: 'outcomes', id: o.id, active: on })}
                        />
                      </li>
                    ))}
                  </ol>
                ) : null}
              </li>
            ))}
          </ul>
          <div className="flex flex-wrap gap-2 border-t border-slate-100 px-3 py-2">
            <Button size="sm" variant="outline" onClick={onAddLesson}>
              <Plus className="h-3.5 w-3.5" aria-hidden />
              Add lesson
            </Button>
            <Button size="sm" variant="outline" onClick={onAddSeveral}>
              <ListPlus className="h-3.5 w-3.5" aria-hidden />
              Add several lessons
            </Button>
          </div>
        </>
      ) : null}
    </div>
  );
}

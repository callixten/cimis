'use client';

import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useSaveCurriculum } from '@/hooks/rq/useAdminCurriculum';
import type { Outcome, Topic, Unit } from '@/types/admin';

/**
 * What the tree is editing: a kind, the row (null to add) and, when adding, its parent and the
 * next free number. Lessons are the curriculum's topics.
 */
export type TreeEdit =
  | { kind: 'units'; row: Unit | null; parentId: string; next?: number }
  | { kind: 'topics'; row: Topic | null; parentId: string; next?: number }
  | { kind: 'outcomes'; row: Outcome | null; parentId: string; next?: number };

const UNIT_FIELDS: FieldSpec[] = [
  { name: 'unitNo', label: 'Unit number', kind: 'number', required: true, min: 1, max: 99 },
  { name: 'title', label: 'Title', required: true, maxLength: 200 },
  { name: 'keyCompetence', label: 'Key competence', kind: 'textarea', maxLength: 500 },
];
const TOPIC_FIELDS: FieldSpec[] = [
  { name: 'topicNo', label: 'Lesson number', kind: 'number', required: true, min: 1, max: 99 },
  { name: 'title', label: 'Title', required: true, maxLength: 200 },
  {
    name: 'plannedPeriods',
    label: 'Planned periods',
    kind: 'number',
    required: true,
    min: 1,
    max: 200,
    hint: 'The most this lesson can count towards coverage; extra periods never complete another lesson.',
  },
  {
    name: 'plannedTermNo',
    label: 'Planned term',
    kind: 'select',
    required: true,
    numeric: true,
    options: [1, 2, 3].map((n) => ({ value: String(n), label: `Term ${n}` })),
  },
];
const OUTCOME_FIELDS: FieldSpec[] = [
  { name: 'seqNo', label: 'Order', kind: 'number', required: true, min: 1, max: 99 },
  {
    name: 'kind',
    label: 'Kind',
    kind: 'select',
    required: true,
    options: [
      { value: 'KNOWLEDGE', label: 'Knowledge' },
      { value: 'SKILL', label: 'Skill' },
      { value: 'ATTITUDE', label: 'Attitude' },
    ],
  },
  { name: 'description', label: 'Description', kind: 'textarea', required: true, maxLength: 500 },
];

const META = {
  units: { noun: 'unit', fields: UNIT_FIELDS, parentKey: 'syllabusId' },
  topics: { noun: 'lesson', fields: TOPIC_FIELDS, parentKey: 'unitId' },
  outcomes: { noun: 'learning outcome', fields: OUTCOME_FIELDS, parentKey: 'topicId' },
} as const;

function parentOf(edit: TreeEdit): string {
  if (!edit.row) return edit.parentId;
  if (edit.kind === 'units') return edit.row.syllabusId;
  if (edit.kind === 'topics') return edit.row.unitId;
  return edit.row.topicId;
}

function initialFor(edit: TreeEdit | null): object | undefined {
  if (!edit) return undefined;
  if (edit.row) return edit.row;
  const next = edit.next ?? 1;
  if (edit.kind === 'units') return { unitNo: next };
  if (edit.kind === 'topics') return { topicNo: next, plannedTermNo: 1 };
  return { seqNo: next, kind: 'KNOWLEDGE' };
}

/** One dialog for units, lessons and learning outcomes; a row never moves to another parent. */
export function TreeDialog({ edit, onClose }: { edit: TreeEdit | null; onClose: () => void }) {
  const save = useSaveCurriculum();
  const meta = edit ? META[edit.kind] : META.units;

  return (
    <FormDialog
      open={edit !== null}
      onOpenChange={(open) => !open && onClose()}
      title={edit?.row ? `Edit ${meta.noun}` : `New ${meta.noun}`}
      description={
        edit?.kind === 'topics'
          ? 'Planned periods are the denominator of every coverage figure for this subject and grade.'
          : undefined
      }
      fields={meta.fields}
      initial={initialFor(edit)}
      success={`${meta.noun[0].toUpperCase()}${meta.noun.slice(1)} saved`}
      onSubmit={(body) =>
        save.mutateAsync({ kind: edit!.kind, id: edit!.row?.id, body: { ...body, [meta.parentKey]: parentOf(edit!) } })
      }
    />
  );
}

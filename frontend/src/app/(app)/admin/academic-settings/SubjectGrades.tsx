'use client';

import { useState } from 'react';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { Badge, Select } from '@/components/ui';
import {
  useCombinations,
  useGrades,
  useLevels,
  useSaveCurriculum,
  useSetCurriculumActive,
  useSyllabi,
  useVersions,
} from '@/hooks/rq/useAdminCurriculum';
import type { CurriculumVersion, Subject, Syllabus } from '@/types/admin';

/** The newest published version, else the newest: what an administrator usually works on. */
function defaultVersion(versions: CurriculumVersion[] | undefined): string | undefined {
  const active = (versions ?? []).filter((v) => v.active);
  const newest = (list: CurriculumVersion[]) =>
    [...list].sort((a, b) => b.effectiveFrom.localeCompare(a.effectiveFrom))[0]?.id;
  return newest(active.filter((v) => v.status === 'PUBLISHED')) ?? newest(active);
}

/**
 * The grades that teach one subject in a curriculum version: each is a syllabus with its periods
 * per week (and, at A-Level or TVET, its combination). Picking one opens its units and lessons.
 */
export function SubjectGrades({
  subject,
  syllabusId,
  onSyllabus,
}: {
  subject: Subject;
  syllabusId?: string;
  onSyllabus: (id: string | undefined) => void;
}) {
  const versions = useVersions();
  const [chosenVersion, setChosenVersion] = useState<string>();
  const versionId = chosenVersion ?? defaultVersion(versions.data);
  const syllabi = useSyllabi(versionId);
  const grades = useGrades();
  const levels = useLevels();
  const combinations = useCombinations();
  const save = useSaveCurriculum();
  const toggle = useSetCurriculumActive();
  const editor = useEditor<Syllabus>();

  const rows = syllabi.data?.filter((s) => s.subjectId === subject.id);
  const levelOf = (gradeId: string) => grades.data?.find((g) => g.id === gradeId)?.levelId;
  const fields: FieldSpec[] = [
    {
      name: 'gradeId',
      label: 'Grade',
      kind: 'select',
      required: true,
      disabled: Boolean(editor.row),
      options: (grades.data ?? []).filter((g) => g.active).map((g) => ({ value: g.id, label: g.name })),
    },
    {
      name: 'combinationId',
      label: 'Combination',
      kind: 'select',
      disabled: Boolean(editor.row),
      visibleIf: (v) => Boolean(levels.data?.find((l) => l.id === levelOf(v.gradeId))?.hasCombinations),
      optionsFor: (v) =>
        (combinations.data ?? [])
          .filter((c) => c.active && c.levelId === levelOf(v.gradeId))
          .map((c) => ({ value: c.id, label: `${c.code} · ${c.name}`, hint: c.pathwayName ?? undefined })),
      placeholder: 'Common to all classes of the grade',
      hint: 'Leave empty when every class of the grade takes it; choose one for a combination subject.',
    },
    { name: 'periodsPerWeek', label: 'Periods per week', kind: 'number', required: true, min: 1, max: 20 },
  ];

  return (
    <section className="space-y-3 rounded-md border border-slate-200 p-4">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="text-sm font-semibold text-slate-900">{subject.name}: grades that teach it</h2>
          <p className="text-xs text-slate-500">Each grade has its own units, lessons and periods per week.</p>
        </div>
        <div className="w-64">
          <Select
            aria-label="Curriculum version"
            value={versionId}
            onValueChange={(id) => {
              setChosenVersion(id);
              onSyllabus(undefined);
            }}
            placeholder="Curriculum version"
            options={(versions.data ?? []).map((v) => ({
              value: v.id,
              label: `${v.code} · ${v.name}`,
              hint: v.status.toLowerCase(),
            }))}
          />
        </div>
      </div>

      {versionId ? (
        <EntityTable
          title={`In ${versions.data?.find((v) => v.id === versionId)?.code ?? 'this version'}`}
          noun="grade"
          rows={rows}
          loading={syllabi.isLoading}
          error={syllabi.error}
          onRetry={() => void syllabi.refetch()}
          columns={[
            { header: 'Grade', cell: (s) => <span className="font-medium text-slate-900">{s.gradeName}</span> },
            {
              header: 'Combination',
              cell: (s) => (s.combinationCode ? <Badge>{s.combinationCode}</Badge> : <span className="text-slate-400">Common</span>),
            },
            { header: 'Periods / week', cell: (s) => s.periodsPerWeek, numeric: true },
          ]}
          nameOf={(s) => `${s.gradeName} ${s.subjectName}`}
          onAdd={editor.create}
          onEdit={editor.edit}
          onToggle={(s, active) => toggle.mutateAsync({ kind: 'syllabi', id: s.id, active })}
          togglePending={toggle.isPending}
          selectedId={syllabusId}
          onSelect={(s) => onSyllabus(s.id)}
        />
      ) : (
        <p className="text-sm text-slate-500">Create a curriculum version under Curriculum versions first.</p>
      )}

      <FormDialog
        open={editor.open}
        onOpenChange={editor.setOpen}
        title={editor.row ? `Edit ${editor.row.gradeName} ${subject.name}` : `Teach ${subject.name} in a grade`}
        description="Periods per week set how fast the syllabus is expected to be covered."
        fields={fields}
        initial={editor.row ?? undefined}
        success="Saved"
        onSubmit={(body) =>
          save.mutateAsync({
            kind: 'syllabi',
            id: editor.row?.id,
            body: { ...body, subjectId: subject.id, curriculumVersionId: editor.row?.curriculumVersionId ?? versionId },
          })
        }
      />
    </section>
  );
}

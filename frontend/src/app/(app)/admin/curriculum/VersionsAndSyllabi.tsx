'use client';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { Badge, statusTone } from '@/components/ui';
import {
  useCombinations,
  useGrades,
  useLevels,
  useSaveCurriculum,
  useSetCurriculumActive,
  useSubjects,
  useSyllabi,
  useVersions,
} from '@/hooks/rq/useAdminCurriculum';
import type { CurriculumVersion, Syllabus } from '@/types/admin';

const VERSION_FIELDS: FieldSpec[] = [
  { name: 'code', label: 'Code', required: true, maxLength: 24, placeholder: 'CBC-2015' },
  { name: 'name', label: 'Name', required: true, maxLength: 150 },
  { name: 'effectiveFrom', label: 'Takes effect on', kind: 'date', required: true },
  {
    name: 'status',
    label: 'Status',
    kind: 'select',
    required: true,
    options: [
      { value: 'DRAFT', label: 'Draft' },
      { value: 'PUBLISHED', label: 'Published' },
      { value: 'RETIRED', label: 'Retired' },
    ],
  },
];

/** Curriculum versions, and the syllabi (grade × subject) of the chosen one. */
export function VersionsAndSyllabi({
  versionId,
  onVersion,
  syllabusId,
  onSyllabus,
}: {
  versionId?: string;
  onVersion: (id: string) => void;
  syllabusId?: string;
  onSyllabus: (id: string) => void;
}) {
  const versions = useVersions();
  const syllabi = useSyllabi(versionId);
  const grades = useGrades();
  const subjects = useSubjects();
  const save = useSaveCurriculum();
  const toggle = useSetCurriculumActive();
  const version = useEditor<CurriculumVersion>();
  const syllabus = useEditor<Syllabus>();
  const combinations = useCombinations();
  const levels = useLevels();
  const levelOf = (gradeId: string) => grades.data?.find((g) => g.id === gradeId)?.levelId;

  const syllabusFields: FieldSpec[] = [
    {
      name: 'gradeId',
      label: 'Grade',
      kind: 'select',
      required: true,
      disabled: Boolean(syllabus.row),
      options: (grades.data ?? []).filter((g) => g.active).map((g) => ({ value: g.id, label: g.name })),
    },
    {
      name: 'subjectId',
      label: 'Subject',
      kind: 'select',
      required: true,
      disabled: Boolean(syllabus.row),
      options: (subjects.data ?? []).filter((s) => s.active).map((s) => ({ value: s.id, label: s.name })),
    },
    {
      name: 'combinationId',
      label: 'Combination',
      kind: 'select',
      disabled: Boolean(syllabus.row),
      visibleIf: (v) => Boolean(levels.data?.find((l) => l.id === levelOf(v.gradeId))?.hasCombinations),
      optionsFor: (v) =>
        (combinations.data ?? [])
          .filter((c) => c.active && c.levelId === levelOf(v.gradeId))
          .map((c) => ({ value: c.id, label: `${c.code} · ${c.name}`, hint: c.pathwayName ?? undefined })),
      placeholder: 'Common to all classes of the grade',
      hint: 'Leave empty for a course every class of the grade takes (e.g. English); choose one for a combination subject.',
    },
    { name: 'periodsPerWeek', label: 'Periods per week', kind: 'number', required: true, min: 1, max: 20 },
  ];

  return (
    <div className="space-y-6">
      <EntityTable
        title="Curriculum versions"
        noun="version"
        rows={versions.data}
        loading={versions.isLoading}
        error={versions.error}
        onRetry={() => void versions.refetch()}
        columns={[
          { header: 'Code', cell: (v) => <span className="font-mono text-xs">{v.code}</span> },
          { header: 'Name', cell: (v) => <span className="font-medium text-slate-900">{v.name}</span> },
          { header: 'Effective', cell: (v) => v.effectiveFrom },
          { header: 'Stage', cell: (v) => <Badge tone={statusTone(v.status)}>{v.status.toLowerCase()}</Badge> },
        ]}
        nameOf={(v) => v.name}
        onAdd={version.create}
        onEdit={version.edit}
        onToggle={(v, active) => toggle.mutateAsync({ kind: 'versions', id: v.id, active })}
        togglePending={toggle.isPending}
        selectedId={versionId}
        onSelect={(v) => onVersion(v.id)}
      />

      {versionId ? (
        <EntityTable
          title="Syllabi in this version"
          noun="syllabus"
          rows={syllabi.data}
          loading={syllabi.isLoading}
          error={syllabi.error}
          columns={[
            { header: 'Grade', cell: (s) => s.gradeName },
            { header: 'Subject', cell: (s) => <span className="font-medium text-slate-900">{s.subjectName}</span> },
            {
              header: 'Combination',
              cell: (s) => (s.combinationCode ? <Badge>{s.combinationCode}</Badge> : <span className="text-slate-400">Common</span>),
            },
            { header: 'Periods / week', cell: (s) => s.periodsPerWeek, numeric: true },
          ]}
          nameOf={(s) => `${s.gradeName} ${s.subjectName}`}
          onAdd={syllabus.create}
          onEdit={syllabus.edit}
          onToggle={(s, active) => toggle.mutateAsync({ kind: 'syllabi', id: s.id, active })}
          togglePending={toggle.isPending}
          selectedId={syllabusId}
          onSelect={(s) => onSyllabus(s.id)}
        />
      ) : (
        <p className="text-sm text-slate-500">Choose a version to see its syllabi.</p>
      )}

      <FormDialog
        open={version.open}
        onOpenChange={version.setOpen}
        title={version.row ? `Edit ${version.row.name}` : 'New curriculum version'}
        fields={VERSION_FIELDS}
        initial={version.row ?? { status: 'DRAFT' }}
        success="Curriculum version saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'versions', id: version.row?.id, body })}
      />
      <FormDialog
        open={syllabus.open}
        onOpenChange={syllabus.setOpen}
        title={syllabus.row ? `Edit ${syllabus.row.gradeName} ${syllabus.row.subjectName}` : 'New syllabus'}
        description="Periods per week set how fast the syllabus is expected to be covered."
        fields={syllabusFields}
        initial={syllabus.row ?? undefined}
        success="Syllabus saved"
        onSubmit={(body) =>
          save.mutateAsync({
            kind: 'syllabi',
            id: syllabus.row?.id,
            body: { ...body, curriculumVersionId: syllabus.row?.curriculumVersionId ?? versionId },
          })
        }
      />
    </div>
  );
}

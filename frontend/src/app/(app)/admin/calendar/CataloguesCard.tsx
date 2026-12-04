'use client';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { useGrades, useSaveAcademic, useSetAcademicActive, useSubjects } from '@/hooks/rq/useAdminCurriculum';
import type { Grade, Subject } from '@/types/admin';

const BANDS = [
  { value: 'P1_P3', label: 'Lower primary (P1-P3)' },
  { value: 'P4_P6', label: 'Upper primary (P4-P6)' },
  { value: 'S1_S3', label: 'Lower secondary (S1-S3)' },
  { value: 'S4_S6', label: 'Upper secondary (S4-S6)' },
];

const GRADE_FIELDS: FieldSpec[] = [
  { name: 'code', label: 'Code', required: true, maxLength: 8, placeholder: 'P5' },
  { name: 'name', label: 'Name', required: true, maxLength: 40, placeholder: 'Primary 5' },
  { name: 'levelBand', label: 'Level band', kind: 'select', required: true, options: BANDS },
  { name: 'sortOrder', label: 'Display order', kind: 'number', required: true, min: 0, max: 99 },
];
const SUBJECT_FIELDS: FieldSpec[] = [
  { name: 'code', label: 'Code', required: true, maxLength: 16, placeholder: 'MATH' },
  { name: 'name', label: 'Name', required: true, maxLength: 100 },
];

const code = (r: { code: string }) => <span className="font-mono text-xs">{r.code}</span>;

/** Grades and subjects: the two catalogues every syllabus is built from. */
export function CataloguesCard() {
  const grades = useGrades();
  const subjects = useSubjects();
  const save = useSaveAcademic();
  const toggle = useSetAcademicActive();
  const grade = useEditor<Grade>();
  const subject = useEditor<Subject>();

  return (
    <div className="space-y-6">
      <EntityTable
        title="Grades"
        noun="grade"
        rows={grades.data}
        loading={grades.isLoading}
        error={grades.error}
        onRetry={() => void grades.refetch()}
        columns={[
          { header: 'Code', cell: code },
          { header: 'Name', cell: (g) => <span className="font-medium text-slate-900">{g.name}</span> },
          { header: 'Band', cell: (g) => BANDS.find((b) => b.value === g.levelBand)?.label ?? g.levelBand },
          { header: 'Order', cell: (g) => g.sortOrder, numeric: true },
        ]}
        nameOf={(g) => g.name}
        onAdd={grade.create}
        onEdit={grade.edit}
        onToggle={(g, active) => toggle.mutateAsync({ kind: 'grades', id: g.id, active })}
        togglePending={toggle.isPending}
      />
      <EntityTable
        title="Subjects"
        noun="subject"
        rows={subjects.data}
        loading={subjects.isLoading}
        error={subjects.error}
        onRetry={() => void subjects.refetch()}
        columns={[
          { header: 'Code', cell: code },
          { header: 'Name', cell: (s) => <span className="font-medium text-slate-900">{s.name}</span> },
        ]}
        nameOf={(s) => s.name}
        onAdd={subject.create}
        onEdit={subject.edit}
        onToggle={(s, active) => toggle.mutateAsync({ kind: 'subjects', id: s.id, active })}
        togglePending={toggle.isPending}
      />

      <FormDialog
        open={grade.open}
        onOpenChange={grade.setOpen}
        title={grade.row ? `Edit ${grade.row.name}` : 'New grade'}
        fields={GRADE_FIELDS}
        initial={grade.row ?? undefined}
        success="Grade saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'grades', id: grade.row?.id, body })}
      />
      <FormDialog
        open={subject.open}
        onOpenChange={subject.setOpen}
        title={subject.row ? `Edit ${subject.row.name}` : 'New subject'}
        fields={SUBJECT_FIELDS}
        initial={subject.row ?? undefined}
        success="Subject saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'subjects', id: subject.row?.id, body })}
      />
    </div>
  );
}

'use client';

import { useState } from 'react';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { useSaveAcademic, useSetAcademicActive, useSubjects } from '@/hooks/rq/useAdminCurriculum';
import type { Subject } from '@/types/admin';
import { SubjectGrades } from './SubjectGrades';
import { UnitsAndLessons } from './UnitsAndLessons';

const SUBJECT_FIELDS: FieldSpec[] = [
  { name: 'code', label: 'Code', required: true, maxLength: 16, placeholder: 'MATH' },
  { name: 'name', label: 'Name', required: true, maxLength: 100 },
];

/**
 * Subjects, and what each teaches: pick a subject, then a grade that teaches it (a syllabus),
 * then build its units and lessons.
 */
export function SubjectsCard() {
  const subjects = useSubjects();
  const save = useSaveAcademic();
  const toggle = useSetAcademicActive();
  const editor = useEditor<Subject>();
  const [subjectId, setSubjectId] = useState<string>();
  const [syllabusId, setSyllabusId] = useState<string>();
  const subject = subjects.data?.find((s) => s.id === subjectId);

  return (
    <div className="space-y-6">
      <EntityTable
        title="Subjects"
        noun="subject"
        rows={subjects.data}
        loading={subjects.isLoading}
        error={subjects.error}
        onRetry={() => void subjects.refetch()}
        columns={[
          { header: 'Code', cell: (s) => <span className="font-mono text-xs">{s.code}</span> },
          { header: 'Name', cell: (s) => <span className="font-medium text-slate-900">{s.name}</span> },
        ]}
        nameOf={(s) => s.name}
        onAdd={editor.create}
        onEdit={editor.edit}
        onToggle={(s, active) => toggle.mutateAsync({ kind: 'subjects', id: s.id, active })}
        togglePending={toggle.isPending}
        selectedId={subjectId}
        onSelect={(s) => {
          setSubjectId(s.id);
          setSyllabusId(undefined);
        }}
      />

      {subject ? (
        <SubjectGrades subject={subject} syllabusId={syllabusId} onSyllabus={setSyllabusId} />
      ) : (
        <p className="text-sm text-slate-500">Choose a subject to see the grades that teach it, then its units and lessons.</p>
      )}

      {subject && syllabusId ? <UnitsAndLessons syllabusId={syllabusId} /> : null}

      <FormDialog
        open={editor.open}
        onOpenChange={editor.setOpen}
        title={editor.row ? `Edit ${editor.row.name}` : 'New subject'}
        fields={SUBJECT_FIELDS}
        initial={editor.row ?? undefined}
        success="Subject saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'subjects', id: editor.row?.id, body })}
      />
    </div>
  );
}

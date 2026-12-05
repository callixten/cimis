'use client';

import { useState } from 'react';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { PageHeader } from '@/components/layout/PageHeader';
import { YearSelect } from '@/components/school/YearSelect';
import { Badge, Card, CardContent } from '@/components/ui';
import { useSaveClass, useSchoolClasses, useSchoolLookups, useSetClassActive } from '@/hooks/rq/useSchool';
import type { SchoolClass } from '@/types/school';

export default function SchoolClassesPage() {
  const [yearId, setYearId] = useState<string>();
  const lookups = useSchoolLookups();
  const classes = useSchoolClasses(yearId);
  const save = useSaveClass();
  const toggle = useSetClassActive();
  const editor = useEditor<SchoolClass>();

  const grades = lookups.data?.grades ?? [];
  const combinations = lookups.data?.combinations ?? [];
  const levels = lookups.data?.levels ?? [];
  const needsCombination = (v: Record<string, string>) =>
    Boolean(levels.find((l) => l.id === v.levelId)?.hasCombinations);

  const fields: FieldSpec[] = [
    {
      name: 'academicYearId',
      label: 'Academic year',
      kind: 'select',
      required: true,
      options: (lookups.data?.years ?? []).map((y) => ({ value: y.id, label: y.name })),
    },
    {
      name: 'levelId',
      label: 'Level',
      kind: 'select',
      required: true,
      options: levels.map((l) => ({ value: l.id, label: l.name })),
    },
    {
      name: 'gradeId',
      label: 'Grade',
      kind: 'select',
      required: true,
      optionsFor: (v) =>
        grades.filter((g) => g.levelId === v.levelId).map((g) => ({ value: g.id, label: `${g.code} · ${g.name}` })),
      placeholder: 'Choose the level first',
    },
    {
      name: 'combinationId',
      label: 'Combination / pathway',
      kind: 'select',
      required: true,
      visibleIf: needsCombination,
      optionsFor: (v) =>
        combinations
          .filter((c) => c.levelId === v.levelId)
          .map((c) => ({ value: c.id, label: `${c.code} · ${c.name}`, hint: c.pathwayName })),
      hint:
        combinations.length === 0
          ? 'Your school offers no combinations yet. Add them under Combinations & pathways.'
          : 'Only the combinations your school offers. Decides which courses the class follows.',
    },
    { name: 'name', label: 'Class name', required: true, maxLength: 40, placeholder: 'P5 A or S5 MPC' },
  ];

  return (
    <div className="space-y-4">
      <PageHeader
        title="Classes"
        description="The classes (streams) of your school in each academic year. A class follows the courses of its grade."
        actions={<YearSelect value={yearId} onChange={setYearId} />}
      />
      <Card>
        <CardContent className="pt-4">
          <EntityTable
            title="Classes this year"
            noun="class"
            rows={classes.data}
            loading={classes.isLoading || !yearId}
            error={classes.error}
            onRetry={() => void classes.refetch()}
            columns={[
              { header: 'Class', cell: (c) => <span className="font-medium text-slate-900">{c.name}</span> },
              { header: 'Level', cell: (c) => c.levelName },
              { header: 'Grade', cell: (c) => `${c.gradeCode} · ${c.gradeName}` },
              {
                header: 'Combination',
                cell: (c) =>
                  c.combinationCode ? (
                    <span title={c.combinationName ?? undefined}>
                      <Badge>{c.combinationCode}</Badge>
                    </span>
                  ) : (
                    <span className="text-slate-400">—</span>
                  ),
              },
              { header: 'Students', cell: (c) => c.students, numeric: true },
              { header: 'Courses allocated', cell: (c) => c.assignments, numeric: true },
            ]}
            nameOf={(c) => c.name}
            onAdd={editor.create}
            onEdit={editor.edit}
            onToggle={(c, active) => toggle.mutateAsync({ id: c.id, active })}
            togglePending={toggle.isPending}
          />
        </CardContent>
      </Card>
      <FormDialog
        open={editor.open}
        onOpenChange={editor.setOpen}
        title={editor.row ? `Edit ${editor.row.name}` : 'New class'}
        fields={fields}
        initial={editor.row ?? { academicYearId: yearId }}
        submitLabel={editor.row ? 'Save changes' : 'Create class'}
        success={editor.row ? 'Class saved' : 'Class created'}
        onSubmit={(body) => save.mutateAsync({ id: editor.row?.id, body })}
      />
    </div>
  );
}

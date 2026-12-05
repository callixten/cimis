'use client';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { Badge } from '@/components/ui';
import { useLevels, useSaveAcademic, useSetAcademicActive } from '@/hooks/rq/useAdminCurriculum';
import type { Level } from '@/types/admin';

const YES_NO = [
  { value: 'true', label: 'Yes - each class follows one combination or trade' },
  { value: 'false', label: 'No' },
];

const FIELDS: FieldSpec[] = [
  { name: 'code', label: 'Code', required: true, maxLength: 16, placeholder: 'A_LEVEL', hint: 'Letters, digits and _' },
  { name: 'name', label: 'Name', required: true, maxLength: 60, placeholder: 'A-Level' },
  { name: 'sortOrder', label: 'Display order', kind: 'number', required: true, min: 0, max: 99 },
  {
    name: 'hasCombinations',
    label: 'Classes follow a combination',
    kind: 'select',
    required: true,
    options: YES_NO,
    hint: 'Cannot change once schools have classes at this level.',
  },
];

/**
 * Education levels. Grades and pathways belong to one, schools tick the ones they offer, and at
 * a level with combinations every class must follow one.
 */
export function LevelsCard() {
  const levels = useLevels();
  const save = useSaveAcademic();
  const toggle = useSetAcademicActive();
  const editor = useEditor<Level>();

  return (
    <>
      <EntityTable
        title="Levels"
        noun="level"
        rows={levels.data}
        loading={levels.isLoading}
        error={levels.error}
        onRetry={() => void levels.refetch()}
        columns={[
          { header: 'Code', cell: (l) => <span className="font-mono text-xs">{l.code}</span> },
          { header: 'Name', cell: (l) => <span className="font-medium text-slate-900">{l.name}</span> },
          { header: 'Order', cell: (l) => l.sortOrder, numeric: true },
          {
            header: 'Combinations',
            cell: (l) => (l.hasCombinations ? <Badge tone="info">Yes</Badge> : <span className="text-slate-400">No</span>),
          },
          { header: 'Grades', cell: (l) => l.grades, numeric: true },
          { header: 'Pathways', cell: (l) => l.pathways, numeric: true },
          { header: 'Schools', cell: (l) => l.schools, numeric: true },
        ]}
        nameOf={(l) => l.name}
        onAdd={editor.create}
        onEdit={editor.edit}
        onToggle={(l, active) => toggle.mutateAsync({ kind: 'levels', id: l.id, active })}
        togglePending={toggle.isPending}
      />
      <FormDialog
        open={editor.open}
        onOpenChange={editor.setOpen}
        title={editor.row ? `Edit ${editor.row.name}` : 'New level'}
        fields={FIELDS}
        initial={editor.row ?? { hasCombinations: 'false' }}
        success="Level saved"
        onSubmit={(body) =>
          save.mutateAsync({
            kind: 'levels',
            id: editor.row?.id,
            body: { ...body, hasCombinations: body.hasCombinations === 'true' },
          })
        }
      />
    </>
  );
}

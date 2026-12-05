'use client';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import {
  useCombinations,
  useLevels,
  usePathways,
  useSaveAcademic,
  useSetAcademicActive,
} from '@/hooks/rq/useAdminCurriculum';
import type { Combination, Pathway } from '@/types/admin';

const code = (r: { code: string }) => <span className="font-mono text-xs">{r.code}</span>;

/**
 * The national list of pathways and the combinations (or TVET trades) under each. Schools tick
 * the ones they offer; syllabi can belong to one combination.
 */
export function PathwaysCard() {
  const pathways = usePathways();
  const combinations = useCombinations();
  const save = useSaveAcademic();
  const toggle = useSetAcademicActive();
  const pathway = useEditor<Pathway>();
  const combination = useEditor<Combination>();
  const levels = useLevels();

  const pathwayFields: FieldSpec[] = [
    { name: 'code', label: 'Code', required: true, maxLength: 16, placeholder: 'GEN' },
    { name: 'name', label: 'Name', required: true, maxLength: 100, placeholder: 'General Education' },
    {
      name: 'levelId',
      label: 'Level',
      kind: 'select',
      required: true,
      options: (levels.data ?? [])
        .filter((l) => l.hasCombinations && (l.active || l.id === pathway.row?.levelId))
        .map((l) => ({ value: l.id, label: l.name })),
      hint: 'Only levels whose classes follow a combination (set under Levels).',
    },
    { name: 'sortOrder', label: 'Display order', kind: 'number', required: true, min: 0, max: 99 },
  ];

  const combinationFields: FieldSpec[] = [
    {
      name: 'pathwayId',
      label: 'Pathway',
      kind: 'select',
      required: true,
      options: (pathways.data ?? [])
        .filter((p) => p.active)
        .map((p) => ({ value: p.id, label: `${p.name} (${p.levelName})` })),
      disabled: Boolean(combination.row),
    },
    { name: 'code', label: 'Code', required: true, maxLength: 16, placeholder: 'MPC' },
    {
      name: 'name',
      label: 'Name',
      required: true,
      maxLength: 150,
      placeholder: 'Mathematics, Physics, Computer Science',
    },
  ];

  return (
    <div className="space-y-6">
      <EntityTable
        title="Pathways"
        noun="pathway"
        rows={pathways.data}
        loading={pathways.isLoading}
        error={pathways.error}
        onRetry={() => void pathways.refetch()}
        columns={[
          { header: 'Code', cell: code },
          { header: 'Name', cell: (p) => <span className="font-medium text-slate-900">{p.name}</span> },
          { header: 'Level', cell: (p) => p.levelName },
          { header: 'Combinations', cell: (p) => p.combinations, numeric: true },
        ]}
        nameOf={(p) => p.name}
        onAdd={pathway.create}
        onEdit={pathway.edit}
        onToggle={(p, active) => toggle.mutateAsync({ kind: 'pathways', id: p.id, active })}
        togglePending={toggle.isPending}
      />
      <EntityTable
        title="Combinations & trades"
        noun="combination"
        rows={combinations.data}
        loading={combinations.isLoading}
        error={combinations.error}
        onRetry={() => void combinations.refetch()}
        columns={[
          { header: 'Code', cell: code },
          { header: 'Name', cell: (c) => <span className="font-medium text-slate-900">{c.name}</span> },
          { header: 'Pathway', cell: (c) => c.pathwayName ?? '—' },
          { header: 'Level', cell: (c) => c.levelName ?? '—' },
        ]}
        nameOf={(c) => c.code}
        onAdd={combination.create}
        onEdit={combination.edit}
        onToggle={(c, active) => toggle.mutateAsync({ kind: 'combinations', id: c.id, active })}
        togglePending={toggle.isPending}
      />

      <FormDialog
        open={pathway.open}
        onOpenChange={pathway.setOpen}
        title={pathway.row ? `Edit ${pathway.row.name}` : 'New pathway'}
        fields={pathwayFields}
        initial={pathway.row ?? { sortOrder: 0 }}
        success="Pathway saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'pathways', id: pathway.row?.id, body })}
      />
      <FormDialog
        open={combination.open}
        onOpenChange={combination.setOpen}
        title={combination.row ? `Edit ${combination.row.code}` : 'New combination'}
        description="A-Level combination or TVET trade. Schools choose from this list."
        fields={combinationFields}
        initial={combination.row ?? undefined}
        success="Combination saved"
        onSubmit={(body) =>
          save.mutateAsync({
            kind: 'combinations',
            id: combination.row?.id,
            // A disabled select is still sent, so editing keeps the pathway.
            body: { ...body, pathwayId: body.pathwayId ?? combination.row?.pathwayId ?? null },
          })
        }
      />
    </div>
  );
}

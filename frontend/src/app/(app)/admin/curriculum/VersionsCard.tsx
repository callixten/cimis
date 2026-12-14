'use client';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { Badge, statusTone } from '@/components/ui';
import { useSaveCurriculum, useSetCurriculumActive, useVersions } from '@/hooks/rq/useAdminCurriculum';
import type { CurriculumVersion } from '@/types/admin';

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

/** Curriculum versions: schools allocate courses from the published ones. */
export function VersionsCard() {
  const versions = useVersions();
  const save = useSaveCurriculum();
  const toggle = useSetCurriculumActive();
  const version = useEditor<CurriculumVersion>();

  return (
    <>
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
      />
      <FormDialog
        open={version.open}
        onOpenChange={version.setOpen}
        title={version.row ? `Edit ${version.row.name}` : 'New curriculum version'}
        fields={VERSION_FIELDS}
        initial={version.row ?? { status: 'DRAFT' }}
        success="Curriculum version saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'versions', id: version.row?.id, body })}
      />
    </>
  );
}

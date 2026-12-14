'use client';

import { Pencil, Plus } from 'lucide-react';

import { ActiveBadge, ActiveToggle } from '@/components/admin/ActiveToggle';
import { Button } from '@/components/ui';

/** Edit, deactivate and (optionally) add-a-child buttons for one row of the units tree. */
export function RowActions({
  label,
  active,
  onEdit,
  onToggle,
  onAdd,
  addLabel,
}: {
  label: string;
  active: boolean;
  onEdit: () => void;
  onToggle: (active: boolean) => Promise<unknown>;
  onAdd?: () => void;
  addLabel?: string;
}) {
  return (
    <div className="flex shrink-0 flex-wrap items-center gap-1">
      {!active ? <ActiveBadge active={false} /> : null}
      {onAdd ? (
        <Button size="sm" variant="ghost" onClick={onAdd}>
          <Plus className="h-3.5 w-3.5" aria-hidden />
          {addLabel}
        </Button>
      ) : null}
      <Button size="icon" variant="ghost" onClick={onEdit} aria-label={`Edit ${label}`}>
        <Pencil className="h-3.5 w-3.5" aria-hidden />
      </Button>
      <ActiveToggle active={active} name={label} onToggle={onToggle} />
    </div>
  );
}

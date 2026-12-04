'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import { Badge, Button, ConfirmDialog } from '@/components/ui';
import { errorMessage } from '@/lib/api/client';

export function ActiveBadge({ active }: { active: boolean }) {
  return <Badge tone={active ? 'success' : 'neutral'}>{active ? 'Active' : 'Inactive'}</Badge>;
}

/**
 * Deactivate or reactivate a row. Nothing in the admin panel is deleted: a row in use by
 * teaching records stays, inactive, so the history it explains is never lost.
 */
export function ActiveToggle({
  active,
  name,
  consequence,
  pending,
  onToggle,
}: {
  active: boolean;
  /** What the row is called, e.g. "GS Kacyiru". */
  name: string;
  /** What deactivating it does, in the reader's terms. */
  consequence?: string;
  pending?: boolean;
  onToggle: (active: boolean) => Promise<unknown>;
}) {
  const [open, setOpen] = useState(false);

  const run = async () => {
    try {
      await onToggle(!active);
      toast.success(`${name} ${active ? 'deactivated' : 'reactivated'}`);
      setOpen(false);
    } catch (e) {
      toast.error(errorMessage(e, 'Could not change it'));
    }
  };

  return (
    <>
      <Button size="sm" variant={active ? 'ghost' : 'outline'} onClick={() => setOpen(true)}>
        {active ? 'Deactivate' : 'Reactivate'}
      </Button>
      <ConfirmDialog
        open={open}
        onOpenChange={setOpen}
        title={active ? `Deactivate ${name}?` : `Reactivate ${name}?`}
        consequence={
          active
            ? (consequence ?? `${name} will no longer be offered in lists and pickers.`)
            : `${name} will be offered again.`
        }
        detail={active ? 'Nothing is deleted; you can reactivate it at any time.' : undefined}
        confirmLabel={active ? 'Deactivate' : 'Reactivate'}
        tone={active ? 'danger' : 'default'}
        pending={pending}
        onConfirm={() => void run()}
      />
    </>
  );
}

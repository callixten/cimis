'use client';

import { useState } from 'react';
import { Copy } from 'lucide-react';
import { toast } from 'sonner';

import { Button, ConfirmDialog } from '@/components/ui';
import { useAcademicYear } from '@/context/AcademicYearContext';
import { useCopyFromLastYear } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import type { CopyKind } from '@/types/school';

const NOUN: Record<CopyKind, string> = { classes: 'classes', teachers: 'staff' };

/**
 * Sits beside an Add button. Brings last year's rows into the year selected in the header, then
 * the user edits from there. Rows already in this year are kept, never duplicated.
 */
export function CopyFromLastYearButton({ kind, small = false }: { kind: CopyKind; small?: boolean }) {
  const { year } = useAcademicYear();
  const copy = useCopyFromLastYear();
  const [open, setOpen] = useState(false);
  const noun = NOUN[kind];

  const run = async () => {
    try {
      const result = await copy.mutateAsync(kind);
      setOpen(false);
      const skipped = result.skipped ? ` ${result.skipped} were already there or could not be copied.` : '';
      toast.success(`Copied ${result.copied} ${noun} from ${result.fromYear} into ${result.toYear}.${skipped}`);
    } catch (e) {
      toast.error(errorMessage(e, `Could not copy last year's ${noun}`));
    }
  };

  return (
    <>
      <Button variant="outline" size={small ? 'sm' : undefined} onClick={() => setOpen(true)} disabled={!year}>
        <Copy className="h-4 w-4" aria-hidden />
        Copy from last year
      </Button>
      <ConfirmDialog
        open={open}
        onOpenChange={setOpen}
        title={`Copy last year's ${noun}?`}
        consequence={`Last year's ${noun} are added to ${year?.name ?? 'this year'}. You can edit them afterwards.`}
        detail={`${noun[0].toUpperCase()}${noun.slice(1)} already in ${year?.name ?? 'this year'} are kept, not duplicated.`}
        confirmLabel="Copy"
        pending={copy.isPending}
        onConfirm={() => void run()}
      />
    </>
  );
}

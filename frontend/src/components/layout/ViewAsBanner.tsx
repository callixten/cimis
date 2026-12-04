'use client';

import { Eye } from 'lucide-react';
import { toast } from 'sonner';

import { Button } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { useEndViewAs } from '@/hooks/rq/useViewAs';
import { errorMessage } from '@/lib/api/client';

/** Always visible while viewing as a level, so nobody forgets whose screens they are acting on. */
export function ViewAsBanner() {
  const { viewAs } = useAuth();
  const end = useEndViewAs();
  if (!viewAs) return null;

  const exit = async () => {
    try {
      await end.mutateAsync();
      toast.success('Back to System Administrator');
    } catch (e) {
      toast.error(errorMessage(e, 'Could not switch back'));
    }
  };

  return (
    <div
      role="status"
      className="flex flex-wrap items-center justify-between gap-2 border-b border-brand/20 bg-brand-light px-4 py-2 text-sm text-brand sm:px-6"
    >
      <p className="flex min-w-0 items-center gap-2">
        <Eye className="h-4 w-4 shrink-0" aria-hidden />
        <span className="truncate">
          Viewing as <strong>{viewAs.effectiveRoleLabel}</strong> · {viewAs.orgName}. Actions are recorded under your
          own account.
        </span>
      </p>
      <Button size="sm" variant="outline" onClick={() => void exit()} loading={end.isPending}>
        Exit
      </Button>
    </div>
  );
}

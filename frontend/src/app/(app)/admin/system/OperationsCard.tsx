'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import { Button, Card, CardContent, CardDescription, CardHeader, CardTitle, ConfirmDialog } from '@/components/ui';
import { useClearCaches, useRevokeSessions } from '@/hooks/rq/useAdminSystem';
import { errorMessage } from '@/lib/api/client';

type Operation = 'caches' | 'sessions' | null;

/** Two operations an operator may need after a direct data fix or a suspected leak. */
export function OperationsCard() {
  const [confirming, setConfirming] = useState<Operation>(null);
  const caches = useClearCaches();
  const sessions = useRevokeSessions();

  const run = async () => {
    try {
      if (confirming === 'caches') {
        await caches.mutateAsync();
        toast.success('Caches cleared');
      } else {
        const result = await sessions.mutateAsync();
        toast.success(`${result.revoked} accounts signed out`);
      }
      setConfirming(null);
    } catch (e) {
      toast.error(errorMessage(e, 'The operation failed'));
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Operations</CardTitle>
        <CardDescription>Each one is recorded in the audit log under your account.</CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="max-w-xl text-sm">
            <p className="font-medium text-slate-900">Clear caches</p>
            <p className="text-slate-500">
              Drops cached settings, calendars and token checks, so the next request reads the database again.
            </p>
          </div>
          <Button variant="outline" onClick={() => setConfirming('caches')}>
            Clear caches
          </Button>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="max-w-xl text-sm">
            <p className="font-medium text-slate-900">Sign everyone out</p>
            <p className="text-slate-500">Ends every session except yours. Everyone must sign in again.</p>
          </div>
          <Button variant="danger" onClick={() => setConfirming('sessions')}>
            Sign everyone out
          </Button>
        </div>
      </CardContent>

      <ConfirmDialog
        open={confirming !== null}
        onOpenChange={(open) => !open && setConfirming(null)}
        title={confirming === 'sessions' ? 'Sign everyone out?' : 'Clear all caches?'}
        consequence={
          confirming === 'sessions'
            ? 'Every teacher, head teacher and administrator except you is signed out at once, mid-task if they are working.'
            : 'The next requests are slower while the caches fill again.'
        }
        detail={confirming === 'sessions' ? 'Use it after a suspected leak of a password or a session.' : undefined}
        confirmLabel={confirming === 'sessions' ? 'Sign everyone out' : 'Clear caches'}
        tone={confirming === 'sessions' ? 'danger' : 'default'}
        pending={caches.isPending || sessions.isPending}
        onConfirm={() => void run()}
      />
    </Card>
  );
}

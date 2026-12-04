'use client';

import { Card, CardContent, CardDescription, CardHeader, CardTitle, ErrorState, SkeletonCards, Stat } from '@/components/ui';
import { useSystemStatus } from '@/hooks/rq/useAdminSystem';
import { errorMessage } from '@/lib/api/client';

const n = (v: number) => v.toLocaleString('en-GB');

export function StatusCard() {
  const status = useSystemStatus();
  const s = status.data;

  return (
    <Card>
      <CardHeader>
        <CardTitle>Status</CardTitle>
        <CardDescription>
          {s
            ? `Business date ${s.businessDate} · server time ${new Date(s.serverTime).toLocaleString('en-GB')} · refreshed every minute`
            : 'Health of the database and the data in it.'}
        </CardDescription>
      </CardHeader>
      <CardContent>
        {status.isLoading ? (
          <SkeletonCards />
        ) : status.isError ? (
          <ErrorState message={errorMessage(status.error, 'Could not load the status')} onRetry={() => void status.refetch()} />
        ) : s ? (
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
            <Stat
              label="Database"
              value={s.databaseUp ? 'Reachable' : 'Down'}
              hint={[s.databaseVersion, s.schemaVersion && `schema ${s.schemaVersion}`].filter(Boolean).join(' · ')}
              tone={s.databaseUp ? 'success' : 'danger'}
            />
            <Stat
              label="Accounts"
              value={n(s.activeUsers)}
              hint={`${n(s.lockedUsers)} locked · ${n(s.usersAwaitingPasswordChange)} with a temporary password`}
              tone={s.lockedUsers > 0 ? 'warning' : 'default'}
            />
            <Stat
              label="Teaching records"
              value={n(s.recordsValidated)}
              hint={`validated · ${n(s.recordsAwaitingValidation)} awaiting · ${n(s.recordsRejected)} rejected`}
            />
            <Stat label="Audit entries today" value={n(s.auditRecordsToday)} />
          </div>
        ) : null}
      </CardContent>
    </Card>
  );
}

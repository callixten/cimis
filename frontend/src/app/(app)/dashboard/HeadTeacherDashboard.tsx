'use client';

import Link from 'next/link';
import { ShieldCheck } from 'lucide-react';

import { Button, Card, CardContent, CardDescription, CardHeader, CardTitle, Stat } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { useUnreadCount } from '@/hooks/rq/useNotifications';
import { usePendingRecords } from '@/hooks/rq/useTeachingRecords';

/**
 * Head Teacher / DOS. For now the one job the workflow needs from them - validating lessons.
 * School-wide progress by class, subject and teacher is the next dashboard to build.
 */
export function HeadTeacherDashboard() {
  const { user, viewAs } = useAuth();
  const pending = usePendingRecords(0);
  const unread = useUnreadCount();

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-xl font-semibold text-slate-900">{viewAs?.orgName ?? user?.schoolName}</h1>
        <p className="text-sm text-slate-500">Head Teacher / DOS overview</p>
      </div>

      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <Stat
          label="Lessons awaiting validation"
          value={pending.data ? String(pending.data.totalElements) : '…'}
          hint="Only validated lessons count towards progress"
          tone={pending.data && pending.data.totalElements > 0 ? 'warning' : 'default'}
        />
        <Stat label="Unread alerts" value={unread.data !== undefined ? String(unread.data) : '…'} />
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Validate teaching records</CardTitle>
          <CardDescription>
            Check what teachers recorded against what was taught. A rejected record goes back to the
            teacher with your reason.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <Button asChild>
            <Link href="/validation">
              <ShieldCheck className="h-4 w-4" aria-hidden />
              Open the validation queue
            </Link>
          </Button>
        </CardContent>
      </Card>
    </div>
  );
}

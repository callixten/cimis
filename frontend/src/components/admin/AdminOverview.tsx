'use client';

import Link from 'next/link';

import { PageHeader } from '@/components/layout/PageHeader';
import { ADMIN_NAV_ITEMS } from '@/components/layout/nav-items';
import { ErrorState, SkeletonCards, Stat } from '@/components/ui';
import { useSystemStatus } from '@/hooks/rq/useAdminSystem';
import { errorMessage } from '@/lib/api/client';

const count = (n: number) => n.toLocaleString('en-GB');

/** The System Administrator's landing page: system health at a glance, then the admin areas. */
export function AdminOverview() {
  const status = useSystemStatus();

  return (
    <div className="space-y-6">
      <PageHeader
        title="System administration"
        description="Accounts, organisation, curriculum data, configuration and system operations."
      />

      {status.isLoading ? (
        <SkeletonCards />
      ) : status.isError ? (
        <ErrorState message={errorMessage(status.error, 'Could not load the system status')} onRetry={() => void status.refetch()} />
      ) : status.data ? (
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          <Stat
            label="Database"
            value={status.data.databaseUp ? 'Reachable' : 'Down'}
            hint={status.data.schemaVersion ? `Schema version ${status.data.schemaVersion}` : undefined}
            tone={status.data.databaseUp ? 'success' : 'danger'}
          />
          <Stat
            label="Active accounts"
            value={count(status.data.activeUsers)}
            hint={`${count(status.data.lockedUsers)} locked · ${count(status.data.usersAwaitingPasswordChange)} awaiting a new password`}
            tone={status.data.lockedUsers > 0 ? 'warning' : 'default'}
          />
          <Stat
            label="Active schools"
            value={count(status.data.activeSchools)}
            hint={`${count(status.data.activeDistricts)} districts · ${count(status.data.activeSectors)} sectors`}
          />
          <Stat
            label="Lessons awaiting validation"
            value={count(status.data.recordsAwaitingValidation)}
            hint={`${count(status.data.recordsValidated)} validated · ${count(status.data.recordsRejected)} rejected`}
          />
        </div>
      ) : null}

      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        {ADMIN_NAV_ITEMS.map(({ href, label, description, icon: Icon }) => (
          <Link
            key={href}
            href={href}
            className="flex items-start gap-3 rounded-lg border border-slate-200 bg-white p-4 transition-colors hover:border-brand/40 hover:bg-brand-light/40 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand"
          >
            <Icon className="mt-0.5 h-5 w-5 shrink-0 text-brand" aria-hidden />
            <span>
              <span className="block text-sm font-semibold text-slate-900">{label}</span>
              {description ? <span className="block text-xs text-slate-500">{description}</span> : null}
            </span>
          </Link>
        ))}
      </div>
    </div>
  );
}

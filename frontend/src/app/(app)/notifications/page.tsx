'use client';

import { useState } from 'react';

import { AlertItem } from '@/components/alerts/AlertItem';
import { PageHeader } from '@/components/layout/PageHeader';
import { Empty, ErrorState, Pagination, SkeletonTable } from '@/components/ui';
import { useMarkRead, useNotifications } from '@/hooks/rq/useNotifications';
import { errorMessage } from '@/lib/api/client';

/** Notifications (proposal 11f): alerts, reminders and curriculum updates. Opening one marks it read. */
export default function NotificationsPage() {
  const [page, setPage] = useState(0);
  const { data, isLoading, isError, error, refetch } = useNotifications(page);
  const markRead = useMarkRead();

  return (
    <div className="space-y-4">
      <PageHeader title="Notifications" description="Alerts, reminders and curriculum updates" />
      {isLoading ? (
        <SkeletonTable rows={4} columns={1} />
      ) : isError || !data ? (
        <ErrorState message={errorMessage(error)} onRetry={() => void refetch()} />
      ) : data.content.length === 0 ? (
        <Empty title="No notifications" />
      ) : (
        <>
          <ul className="space-y-2">
            {data.content.map((alert) => (
              <li key={alert.id}>
                <AlertItem alert={alert} onOpen={(a) => !a.read && markRead.mutate(a.id)} />
              </li>
            ))}
          </ul>
          <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPageChange={setPage} />
        </>
      )}
    </div>
  );
}

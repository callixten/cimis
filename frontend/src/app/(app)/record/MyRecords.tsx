'use client';

import { useState } from 'react';

import { Badge, Card, CardContent, CardHeader, CardTitle, Empty, ErrorState, Pagination, SkeletonTable, statusTone } from '@/components/ui';
import { useMyRecords } from '@/hooks/rq/useTeachingRecords';
import { errorMessage } from '@/lib/api/client';
import { dayDate } from '@/lib/format';

const STATUS_LABEL = { SUBMITTED: 'Awaiting validation', VALIDATED: 'Validated', REJECTED: 'Returned' } as const;

/** The teacher's own records, newest first; a returned one shows the head teacher's reason. */
export function MyRecords() {
  const [page, setPage] = useState(0);
  const { data, isLoading, isError, error, refetch } = useMyRecords(page);

  return (
    <Card>
      <CardHeader>
        <CardTitle>My lesson records</CardTitle>
      </CardHeader>
      <CardContent>
        {isLoading ? (
          <SkeletonTable rows={4} columns={2} />
        ) : isError || !data ? (
          <ErrorState message={errorMessage(error)} onRetry={() => void refetch()} />
        ) : data.content.length === 0 ? (
          <Empty title="Nothing recorded yet" hint="Lessons you record appear here with their validation status." />
        ) : (
          <>
            <ul className="divide-y divide-slate-100">
              {data.content.map((r) => (
                <li key={r.id} className="py-3">
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <p className="text-sm font-medium text-slate-900">
                        {r.subjectName} · {r.classGroupName}
                      </p>
                      <p className="text-sm text-slate-600">
                        {r.unitNo}.{r.topicNo} {r.topicTitle} — {r.contentCovered}
                      </p>
                      <p className="text-xs text-slate-400">
                        {dayDate(r.taughtOn)} · {r.periods} period{r.periods === 1 ? '' : 's'}
                        {r.reviewerName ? ` · reviewed by ${r.reviewerName}` : ''}
                      </p>
                      {r.rejectionReason ? (
                        <p className="mt-1 rounded bg-red-50 px-2 py-1 text-xs text-red-700">{r.rejectionReason}</p>
                      ) : null}
                    </div>
                    <Badge tone={statusTone(r.status)}>{STATUS_LABEL[r.status]}</Badge>
                  </div>
                </li>
              ))}
            </ul>
            <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPageChange={setPage} />
          </>
        )}
      </CardContent>
    </Card>
  );
}

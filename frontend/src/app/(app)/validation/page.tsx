'use client';

import { useState } from 'react';
import { Check, X } from 'lucide-react';
import { toast } from 'sonner';

import { PageHeader } from '@/components/layout/PageHeader';
import { Button, Card, ConfirmDialog, Empty, ErrorState, Pagination, SkeletonTable } from '@/components/ui';
import { usePendingRecords, useValidateRecord } from '@/hooks/rq/useTeachingRecords';
import { errorMessage } from '@/lib/api/client';
import { dayDate } from '@/lib/format';
import type { TeachingRecord } from '@/types';
import { RejectDialog } from './RejectDialog';

/**
 * Workflow step 5: the Head Teacher / DOS validates the lessons teachers recorded. Only validated
 * lessons reach the Progress Engine. The queue is the caller's own school, oldest first.
 */
export default function ValidationPage() {
  const [page, setPage] = useState(0);
  const { data, isLoading, isError, error, refetch } = usePendingRecords(page);
  const validate = useValidateRecord();
  const [confirming, setConfirming] = useState<TeachingRecord | null>(null);
  const [rejecting, setRejecting] = useState<TeachingRecord | null>(null);

  const onValidate = async () => {
    if (!confirming) return;
    try {
      await validate.mutateAsync(confirming.id);
      toast.success('Lesson validated');
      setConfirming(null);
    } catch (e) {
      toast.error(errorMessage(e, 'Could not validate'));
    }
  };

  return (
    <div className="space-y-4">
      <PageHeader title="Validate lessons" description="Lessons recorded by teachers in your school, oldest first" />

      <Card>
        {isLoading ? (
          <SkeletonTable rows={5} columns={3} />
        ) : isError || !data ? (
          <ErrorState message={errorMessage(error)} onRetry={() => void refetch()} />
        ) : data.content.length === 0 ? (
          <Empty title="Nothing to validate" hint="New lesson records from your teachers will appear here." />
        ) : (
          <ul className="divide-y divide-slate-100">
            {data.content.map((r) => (
              <li key={r.id} className="flex flex-wrap items-start justify-between gap-3 p-4">
                <div className="min-w-0 flex-1">
                  <p className="text-sm font-semibold text-slate-900">
                    {r.teacherName} · {r.subjectName} · {r.classGroupName}
                  </p>
                  <p className="text-sm text-slate-700">
                    {r.unitNo}.{r.topicNo} {r.topicTitle}
                  </p>
                  <p className="text-sm text-slate-600">{r.contentCovered}</p>
                  {r.remarks ? <p className="text-xs italic text-slate-500">“{r.remarks}”</p> : null}
                  <p className="mt-1 text-xs text-slate-400">
                    Taught {dayDate(r.taughtOn)} · {r.periods} period{r.periods === 1 ? '' : 's'}
                  </p>
                </div>
                <div className="flex shrink-0 gap-2">
                  <Button variant="outline" size="sm" onClick={() => setRejecting(r)}>
                    <X className="h-4 w-4" aria-hidden />
                    Return
                  </Button>
                  <Button size="sm" onClick={() => setConfirming(r)}>
                    <Check className="h-4 w-4" aria-hidden />
                    Validate
                  </Button>
                </div>
              </li>
            ))}
          </ul>
        )}
      </Card>
      {data ? (
        <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPageChange={setPage} />
      ) : null}

      <ConfirmDialog
        open={confirming !== null}
        onOpenChange={(open) => !open && setConfirming(null)}
        title="Validate this lesson?"
        consequence={
          confirming
            ? `${confirming.periods} period(s) of ${confirming.subjectName} for ${confirming.classGroupName} will count towards ${confirming.teacherName}'s syllabus progress.`
            : ''
        }
        detail="A validated record cannot be changed afterwards."
        confirmLabel="Validate"
        pending={validate.isPending}
        onConfirm={() => void onValidate()}
      />
      <RejectDialog record={rejecting} onClose={() => setRejecting(null)} />
    </div>
  );
}

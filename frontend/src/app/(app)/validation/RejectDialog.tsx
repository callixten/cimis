'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import { Button, Dialog, DialogContent, DialogFooter, FieldError, Label, Textarea } from '@/components/ui';
import { useRejectRecord } from '@/hooks/rq/useTeachingRecords';
import { errorMessage } from '@/lib/api/client';
import type { TeachingRecord } from '@/types';

/** Returning a record needs a reason: the teacher reads it and records the lesson again. */
export function RejectDialog({ record, onClose }: { record: TeachingRecord | null; onClose: () => void }) {
  const [reason, setReason] = useState('');
  const [touched, setTouched] = useState(false);
  const reject = useRejectRecord();
  const invalid = reason.trim().length < 3;

  const close = () => {
    setReason('');
    setTouched(false);
    onClose();
  };

  const submit = async () => {
    setTouched(true);
    if (!record || invalid) return;
    try {
      await reject.mutateAsync({ id: record.id, reason: reason.trim() });
      toast.success('Returned to the teacher');
      close();
    } catch (e) {
      toast.error(errorMessage(e, 'Could not return the record'));
    }
  };

  return (
    <Dialog open={record !== null} onOpenChange={(open) => !open && close()}>
      <DialogContent
        title="Return this lesson record"
        description={record ? `${record.teacherName} · ${record.subjectName} · ${record.classGroupName}` : undefined}
      >
        <Label htmlFor="reason">What should the teacher fix?</Label>
        <Textarea
          id="reason"
          value={reason}
          maxLength={500}
          onChange={(e) => setReason(e.target.value)}
          placeholder="e.g. This lesson is already recorded on 25 Nov."
        />
        <FieldError>{touched && invalid ? 'Give a reason the teacher can act on' : undefined}</FieldError>
        <DialogFooter>
          <Button variant="outline" onClick={close}>
            Cancel
          </Button>
          <Button variant="danger" loading={reject.isPending} onClick={() => void submit()}>
            Return to teacher
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

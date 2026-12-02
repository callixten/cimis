'use client';

import { AlertTriangle } from 'lucide-react';

import { Button } from './button';
import { Dialog, DialogClose, DialogContent, DialogFooter } from './dialog';

/**
 * Asks before an action that is awkward to undo (validating or rejecting a teaching record).
 *
 * <p>The companion to `ReverseDialog`, which collects a mandatory reason. This one asks for
 * nothing but a second look, so it is for the forward direction — recording a payment, paying a
 * loan out, opening a cycle — where there is no reason to give, only a fact to confirm.
 *
 * <p><b>`consequence` is the point of the component.</b> "Are you sure?" tells the reader
 * nothing they did not already know; naming the member and the amount, or saying that cash is
 * about to leave the box, is what makes a wrong click visible before it lands. A tick beside a
 * name in a long table is easy to hit by accident, and this exists because one was.
 */
export function ConfirmDialog({
  open,
  onOpenChange,
  title,
  consequence,
  detail,
  confirmLabel = 'Confirm',
  tone = 'default',
  pending,
  onConfirm,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  /** What will happen, in the reader's own terms. Names and amounts, not "this action". */
  consequence: string;
  /** Anything worth knowing that is not the consequence itself, e.g. how to undo it. */
  detail?: string;
  confirmLabel?: string;
  /** `danger` for a record being rejected or removed; `default` for the rest. */
  tone?: 'default' | 'danger';
  pending?: boolean;
  onConfirm: () => void;
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent title={title}>
        <div className="flex items-start gap-3">
          <AlertTriangle
            className={tone === 'danger' ? 'mt-0.5 h-5 w-5 shrink-0 text-danger' : 'mt-0.5 h-5 w-5 shrink-0 text-amber-500'}
            aria-hidden
          />
          <div className="space-y-2 text-sm">
            <p className="font-medium text-slate-900">{consequence}</p>
            {detail ? <p className="text-slate-500">{detail}</p> : null}
          </div>
        </div>

        <DialogFooter>
          <DialogClose asChild>
            <Button type="button" variant="outline">
              Cancel
            </Button>
          </DialogClose>
          <Button
            type="button"
            variant={tone === 'danger' ? 'danger' : 'default'}
            loading={pending}
            onClick={onConfirm}
          >
            {confirmLabel}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

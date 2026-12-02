'use client';

import * as React from 'react';
import * as DialogPrimitive from '@radix-ui/react-dialog';
import { X } from 'lucide-react';

import { cn } from '@/lib/utils';

export const Dialog = DialogPrimitive.Root;
export const DialogTrigger = DialogPrimitive.Trigger;
export const DialogClose = DialogPrimitive.Close;

/**
 * How the heading is painted.
 *
 * <p>`plain` is the default and is what every dialog in the application used before there was a
 * choice: a heading in the same white panel as the body. `brand` gives it a full-width brand bar,
 * which suits a dialog that is a destination in its own right rather than a question about the
 * row behind it.
 *
 * <p>Opt-in on purpose. A tone applied by default would have restyled twelve dialogs as a side
 * effect of wanting one of them to look different.
 */
type Tone = 'plain' | 'brand';

export function DialogContent({
  className,
  title,
  description,
  tone = 'plain',
  children,
}: {
  className?: string;
  title: string;
  description?: string;
  tone?: Tone;
  children: React.ReactNode;
}) {
  const branded = tone === 'brand';

  return (
    <DialogPrimitive.Portal>
      <DialogPrimitive.Overlay className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-sm" />
      <DialogPrimitive.Content
        className={cn(
          // Bottom sheet on a phone, centred panel from sm up: a dialog anchored to the
          // bottom is reachable with a thumb, which matters when the person using this is
          // standing at a meeting.
          'fixed inset-x-0 bottom-0 z-50 max-h-[92dvh] overflow-y-auto rounded-t-xl bg-white ' +
            'shadow-xl sm:inset-x-auto sm:bottom-auto sm:left-1/2 sm:top-1/2 sm:w-full sm:max-w-lg ' +
            'sm:-translate-x-1/2 sm:-translate-y-1/2 sm:rounded-xl',
          // A branded bar has to reach the panel's edges, so the padding moves off the container
          // and onto the two halves; `overflow-hidden` is what keeps the bar inside the rounding.
          branded ? 'overflow-hidden' : 'p-4 sm:p-5',
          className,
        )}
      >
        <div
          className={cn(
            'flex items-start justify-between gap-4',
            branded ? 'bg-brand px-4 py-3.5 sm:px-5' : 'mb-4',
          )}
        >
          <div>
            <DialogPrimitive.Title
              className={cn(
                'text-base font-semibold',
                branded ? 'text-white' : 'text-slate-900',
              )}
            >
              {title}
            </DialogPrimitive.Title>
            {description ? (
              <DialogPrimitive.Description
                className={cn('mt-1 text-sm', branded ? 'text-white/75' : 'text-slate-500')}
              >
                {description}
              </DialogPrimitive.Description>
            ) : null}
          </div>
          <DialogPrimitive.Close
            className={cn(
              'shrink-0',
              branded
                ? 'rounded-full bg-white p-1.5 text-brand hover:bg-white/90'
                : 'rounded p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-600',
            )}
            aria-label="Close"
          >
            <X className="h-4 w-4" aria-hidden />
          </DialogPrimitive.Close>
        </div>
        {branded ? <div className="p-4 sm:p-5">{children}</div> : children}
      </DialogPrimitive.Content>
    </DialogPrimitive.Portal>
  );
}

export function DialogFooter({ children }: { children: React.ReactNode }) {
  return <div className="mt-5 flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">{children}</div>;
}

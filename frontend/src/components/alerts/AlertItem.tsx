import Link from 'next/link';
import { AlertTriangle, BellRing, CheckCircle2, Info, type LucideIcon } from 'lucide-react';

import { Badge, statusTone } from '@/components/ui';
import { ago } from '@/lib/format';
import { cn } from '@/lib/utils';
import type { Notification, Severity } from '@/types';

const ICON: Record<Severity, LucideIcon> = {
  URGENT: BellRing,
  WARNING: AlertTriangle,
  INFO: Info,
  SUCCESS: CheckCircle2,
};

const RAIL: Record<Severity, string> = {
  URGENT: 'border-l-danger',
  WARNING: 'border-l-warning',
  INFO: 'border-l-info',
  SUCCESS: 'border-l-success',
};

/** One alert: severity rail and icon, title, body, age. Unread ones are bold. */
export function AlertItem({
  alert,
  compact = false,
  onOpen,
}: {
  alert: Notification;
  compact?: boolean;
  onOpen?: (alert: Notification) => void;
}) {
  const Icon = ICON[alert.severity];
  const body = (
    <div
      className={cn(
        'flex gap-3 rounded-md border border-l-4 border-slate-200 bg-white p-3 text-left',
        RAIL[alert.severity],
        !alert.read && 'bg-slate-50',
      )}
    >
      <Icon className="mt-0.5 h-4 w-4 shrink-0 text-slate-500" aria-hidden />
      <div className="min-w-0 flex-1">
        <div className="flex flex-wrap items-center gap-2">
          <p className={cn('text-sm text-slate-900', !alert.read ? 'font-semibold' : 'font-medium')}>
            {alert.title}
          </p>
          {!compact ? <Badge tone={statusTone(alert.severity)}>{alert.severity.toLowerCase()}</Badge> : null}
        </div>
        <p className="mt-0.5 text-sm text-slate-600">{alert.body}</p>
        <p className="mt-1 text-xs text-slate-400">{ago(alert.createdAt)}</p>
      </div>
    </div>
  );

  if (alert.linkPath) {
    return (
      <Link href={alert.linkPath} onClick={() => onOpen?.(alert)} className="block hover:opacity-90">
        {body}
      </Link>
    );
  }
  return (
    <button type="button" onClick={() => onOpen?.(alert)} className="block w-full">
      {body}
    </button>
  );
}

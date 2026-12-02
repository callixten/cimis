import { Badge, statusTone } from '@/components/ui';
import { PROGRESS_LABEL, TOPIC_LABEL } from '@/lib/format';
import type { ProgressStatus, TopicStatus } from '@/types';

/** A forecast or topic status, worded and coloured the same everywhere. */
export function StatusBadge({ status }: { status: ProgressStatus | TopicStatus }) {
  const label =
    status in PROGRESS_LABEL
      ? PROGRESS_LABEL[status as ProgressStatus]
      : TOPIC_LABEL[status as TopicStatus];
  return <Badge tone={statusTone(status)}>{label}</Badge>;
}

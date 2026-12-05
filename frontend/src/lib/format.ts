import { format, formatDistanceToNowStrict, parseISO } from 'date-fns';

import type { LevelBand, ProgressStatus, TopicStatus } from '@/types';

/** "18 Dec 2026" from a `YYYY-MM-DD` business date (parsed as a local date, never shifted). */
export function shortDate(iso: string | null | undefined): string {
  return iso ? format(parseISO(iso), 'd MMM yyyy') : '—';
}

/** "Wed 2 Dec" for dates inside the current term. */
export function dayDate(iso: string | null | undefined): string {
  return iso ? format(parseISO(iso), 'EEE d MMM') : '—';
}

/** "3 hours ago" for notification timestamps. */
export function ago(isoInstant: string): string {
  return `${formatDistanceToNowStrict(parseISO(isoInstant))} ago`;
}

/** Teaching weeks keep one decimal; whole weeks drop it. */
export function weeks(value: number | null | undefined): string {
  if (value === null || value === undefined) return '—';
  return Number.isInteger(value) ? String(value) : value.toFixed(1);
}

export const LEVEL_BAND_LABEL: Record<LevelBand, string> = {
  NURSERY: 'Nursery',
  P1_P3: 'P1–P3',
  P4_P6: 'P4–P6',
  S1_S3: 'S1–S3',
  S4_S6: 'S4–S6',
  TVET: 'TVET',
};

/** The built-in level each band belongs to (by level code); a level an administrator adds takes any band. */
export const BAND_LEVEL_CODE: Record<LevelBand, string> = {
  NURSERY: 'NURSERY',
  P1_P3: 'PRIMARY',
  P4_P6: 'PRIMARY',
  S1_S3: 'O_LEVEL',
  S4_S6: 'A_LEVEL',
  TVET: 'TVET',
};

export const PROGRESS_LABEL: Record<ProgressStatus, string> = {
  ON_TRACK: 'On track',
  AT_RISK: 'At risk',
  BEHIND: 'Behind schedule',
};

export const TOPIC_LABEL: Record<TopicStatus, string> = {
  COMPLETED: 'Completed',
  IN_PROGRESS: 'In progress',
  NOT_STARTED: 'Not started',
};

/** The bar colour for a forecast status - the same tone everywhere a status is drawn. */
export function progressTone(status: ProgressStatus): 'success' | 'warning' | 'danger' {
  return status === 'ON_TRACK' ? 'success' : status === 'AT_RISK' ? 'warning' : 'danger';
}

/** The local date as `YYYY-MM-DD`, for date inputs. */
export function todayIso(): string {
  return format(new Date(), 'yyyy-MM-dd');
}

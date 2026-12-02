import type { DocumentType } from '@/types';

/**
 * Query keys, in one place. Every parameter that changes a result is part of its key, and each
 * area has a bare prefix so a mutation can invalidate it wholesale.
 */
export const queryKeys = {
  teacher: {
    all: ['teacher'] as const,
    dashboard: ['teacher', 'dashboard'] as const,
    assignments: ['teacher', 'assignments'] as const,
    syllabus: (assignmentId: string) => ['teacher', 'syllabus', assignmentId] as const,
    schedule: ['teacher', 'schedule'] as const,
    documents: (type: DocumentType | undefined, page: number) =>
      ['teacher', 'documents', type ?? null, page] as const,
    assessments: ['teacher', 'assessments'] as const,
  },
  records: {
    all: ['records'] as const,
    mine: (page: number) => ['records', 'mine', page] as const,
    pending: (page: number) => ['records', 'pending', page] as const,
  },
  notifications: {
    all: ['notifications'] as const,
    list: (page: number) => ['notifications', 'list', page] as const,
    unread: ['notifications', 'unread'] as const,
  },
};

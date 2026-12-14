import type { DocumentType } from '@/types';
import type { AuditFilters, OrgUnitFilters, OrgUnitKind, UserFilters } from '@/types/admin';
import type { StaffFilters, StudentFilters } from '@/types/school';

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
  academicYears: ['academic-years'] as const,
  admin: {
    all: ['admin'] as const,
    users: (filters: UserFilters, page: number) => ['admin', 'users', filters, page] as const,
    usersAll: ['admin', 'users'] as const,
    roles: ['admin', 'roles'] as const,
    org: (level: OrgUnitKind, filters: OrgUnitFilters, page: number) =>
      ['admin', 'org', level, filters, page] as const,
    orgAll: ['admin', 'org'] as const,
    lookup: (level: OrgUnitKind, parentId: string | undefined) =>
      ['admin', 'lookup', level, parentId ?? null] as const,
    lookupAll: ['admin', 'lookup'] as const,
    academic: ['admin', 'academic'] as const,
    years: ['admin', 'academic', 'years'] as const,
    terms: (yearId: string) => ['admin', 'academic', 'terms', yearId] as const,
    breaks: (termId: string) => ['admin', 'academic', 'breaks', termId] as const,
    levels: ['admin', 'academic', 'levels'] as const,
    grades: ['admin', 'academic', 'grades'] as const,
    subjects: ['admin', 'academic', 'subjects'] as const,
    pathways: ['admin', 'academic', 'pathways'] as const,
    combinations: ['admin', 'academic', 'combinations'] as const,
    curriculum: ['admin', 'curriculum'] as const,
    versions: ['admin', 'curriculum', 'versions'] as const,
    syllabi: (versionId: string) => ['admin', 'curriculum', 'syllabi', versionId] as const,
    tree: (syllabusId: string) => ['admin', 'curriculum', 'tree', syllabusId] as const,
    settings: ['admin', 'settings'] as const,
    status: ['admin', 'status'] as const,
    audit: (filters: AuditFilters, page: number) => ['admin', 'audit', filters, page] as const,
  },
  school: {
    all: ['school'] as const,
    profile: ['school', 'profile'] as const,
    staff: (filters: StaffFilters, page: number) => ['school', 'staff', filters, page] as const,
    classes: (yearId: string | undefined) => ['school', 'classes', yearId ?? null] as const,
    students: (filters: StudentFilters, page: number) => ['school', 'students', filters, page] as const,
    assignments: (yearId: string | undefined) => ['school', 'assignments', yearId ?? null] as const,
    lookups: ['school', 'lookups'] as const,
    combinations: ['school', 'combinations'] as const,
    summary: ['school', 'summary'] as const,
  },
};

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { adminAcademicApi, adminCurriculumApi } from '@/lib/api/adminCurriculum';
import type { AcademicKind, BulkLessonsBody, CurriculumKind } from '@/types/admin';
import { queryKeys } from './keys';

// ---------------------------------------------------------------- academic calendar & catalogues

export function useYears() {
  return useQuery({ queryKey: queryKeys.admin.years, queryFn: adminAcademicApi.years });
}

export function useTerms(yearId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.admin.terms(yearId ?? ''),
    queryFn: () => adminAcademicApi.terms(yearId!),
    enabled: Boolean(yearId),
  });
}

export function useBreaks(termId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.admin.breaks(termId ?? ''),
    queryFn: () => adminAcademicApi.breaks(termId!),
    enabled: Boolean(termId),
  });
}

export function useLevels() {
  return useQuery({ queryKey: queryKeys.admin.levels, queryFn: adminAcademicApi.levels });
}

export function useGrades() {
  return useQuery({ queryKey: queryKeys.admin.grades, queryFn: adminAcademicApi.grades });
}

export function useSubjects() {
  return useQuery({ queryKey: queryKeys.admin.subjects, queryFn: adminAcademicApi.subjects });
}

export function usePathways() {
  return useQuery({ queryKey: queryKeys.admin.pathways, queryFn: adminAcademicApi.pathways });
}

export function useCombinations() {
  return useQuery({ queryKey: queryKeys.admin.combinations, queryFn: adminAcademicApi.combinations });
}

// ---------------------------------------------------------------- curriculum

export function useVersions() {
  return useQuery({ queryKey: queryKeys.admin.versions, queryFn: adminCurriculumApi.versions });
}

export function useSyllabi(versionId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.admin.syllabi(versionId ?? ''),
    queryFn: () => adminCurriculumApi.syllabi(versionId!),
    enabled: Boolean(versionId),
  });
}

export function useSyllabusTree(syllabusId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.admin.tree(syllabusId ?? ''),
    queryFn: () => adminCurriculumApi.tree(syllabusId!),
    enabled: Boolean(syllabusId),
  });
}

/**
 * Terms, breaks and topics feed every teaching-day count and completion denominator, so a
 * change here invalidates the teacher area, records and alerts as well as the admin lists.
 */
function useInvalidateProgressInputs(prefix: readonly string[]) {
  const queryClient = useQueryClient();
  return () => {
    void queryClient.invalidateQueries({ queryKey: prefix });
    void queryClient.invalidateQueries({ queryKey: queryKeys.teacher.all });
    void queryClient.invalidateQueries({ queryKey: queryKeys.records.all });
    void queryClient.invalidateQueries({ queryKey: queryKeys.notifications.all });
  };
}

export function useSaveAcademic() {
  const invalidate = useInvalidateProgressInputs(queryKeys.admin.academic);
  return useMutation({
    mutationFn: ({ kind, id, body }: { kind: AcademicKind; id?: string; body: unknown }) =>
      adminAcademicApi.save(kind, id, body),
    onSuccess: invalidate,
  });
}

/** Opens a year as current: the header switch offers it, and the old current year closes. */
export function useOpenYear() {
  const queryClient = useQueryClient();
  const invalidate = useInvalidateProgressInputs(queryKeys.admin.academic);
  return useMutation({
    mutationFn: (id: string) => adminAcademicApi.openYear(id),
    onSuccess: () => {
      invalidate();
      void queryClient.invalidateQueries({ queryKey: queryKeys.academicYears });
    },
  });
}

export function useSetAcademicActive() {
  const invalidate = useInvalidateProgressInputs(queryKeys.admin.academic);
  return useMutation({
    mutationFn: ({ kind, id, active }: { kind: AcademicKind; id: string; active: boolean }) =>
      adminAcademicApi.setActive(kind, id, active),
    onSuccess: invalidate,
  });
}

export function useBulkLessons() {
  const invalidate = useInvalidateProgressInputs(queryKeys.admin.curriculum);
  return useMutation({
    mutationFn: ({ unitId, body }: { unitId: string; body: BulkLessonsBody }) =>
      adminCurriculumApi.bulkTopics(unitId, body),
    onSuccess: invalidate,
  });
}

export function useSaveCurriculum() {
  const invalidate = useInvalidateProgressInputs(queryKeys.admin.curriculum);
  return useMutation({
    mutationFn: ({ kind, id, body }: { kind: CurriculumKind; id?: string; body: unknown }) =>
      adminCurriculumApi.save(kind, id, body),
    onSuccess: invalidate,
  });
}

export function useSetCurriculumActive() {
  const invalidate = useInvalidateProgressInputs(queryKeys.admin.curriculum);
  return useMutation({
    mutationFn: ({ kind, id, active }: { kind: CurriculumKind; id: string; active: boolean }) =>
      adminCurriculumApi.setActive(kind, id, active),
    onSuccess: invalidate,
  });
}

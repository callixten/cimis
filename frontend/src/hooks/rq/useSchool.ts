import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { schoolApi } from '@/lib/api/school';
import type { CopyKind, FormBody, SchoolProfileBody, StaffFilters, StudentFilters } from '@/types/school';
import { queryKeys } from './keys';

/** Every school screen reads the counts and pickers too, so a change refreshes the whole area. */
function useInvalidateSchool() {
  const queryClient = useQueryClient();
  return () => void queryClient.invalidateQueries({ queryKey: queryKeys.school.all });
}

export function useSchoolProfile() {
  return useQuery({ queryKey: queryKeys.school.profile, queryFn: schoolApi.profile });
}

export function useSaveSchoolProfile() {
  const invalidate = useInvalidateSchool();
  return useMutation({ mutationFn: (body: SchoolProfileBody) => schoolApi.saveProfile(body), onSuccess: invalidate });
}

export function useUploadLogo() {
  const invalidate = useInvalidateSchool();
  return useMutation({ mutationFn: (file: File) => schoolApi.uploadLogo(file), onSuccess: invalidate });
}

export function useDeleteLogo() {
  const invalidate = useInvalidateSchool();
  return useMutation({ mutationFn: () => schoolApi.deleteLogo(), onSuccess: invalidate });
}

export function useCopyFromLastYear() {
  const invalidate = useInvalidateSchool();
  return useMutation({ mutationFn: (kind: CopyKind) => schoolApi.copyFromLastYear(kind), onSuccess: invalidate });
}

export function useLeaveYear() {
  const invalidate = useInvalidateSchool();
  return useMutation({ mutationFn: (id: string) => schoolApi.leaveYear(id), onSuccess: invalidate });
}

export function useSchoolLookups() {
  return useQuery({ queryKey: queryKeys.school.lookups, queryFn: schoolApi.lookups, staleTime: 60_000 });
}

export function useSchoolCombinations() {
  return useQuery({ queryKey: queryKeys.school.combinations, queryFn: schoolApi.combinations });
}

export function useSaveSchoolCombinations() {
  const invalidate = useInvalidateSchool();
  return useMutation({
    mutationFn: (combinationIds: string[]) => schoolApi.saveCombinations(combinationIds),
    onSuccess: invalidate,
  });
}

export function useSchoolSummary() {
  return useQuery({ queryKey: queryKeys.school.summary, queryFn: schoolApi.summary });
}

export function useStaff(filters: StaffFilters, page: number) {
  return useQuery({
    queryKey: queryKeys.school.staff(filters, page),
    queryFn: () => schoolApi.staff(filters, page),
    placeholderData: keepPreviousData,
  });
}

export function useSaveStaff() {
  const invalidate = useInvalidateSchool();
  return useMutation({
    mutationFn: ({ id, body }: { id?: string; body: FormBody }) => schoolApi.saveStaff(id, body),
    onSuccess: invalidate,
  });
}

export function useResetStaffPassword() {
  return useMutation({
    mutationFn: ({ id, temporaryPassword }: { id: string; temporaryPassword: string }) =>
      schoolApi.resetStaffPassword(id, temporaryPassword),
  });
}

export function useSetStaffActive() {
  const invalidate = useInvalidateSchool();
  return useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) => schoolApi.setStaffActive(id, active),
    onSuccess: invalidate,
  });
}

export function useSchoolClasses(yearId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.school.classes(yearId),
    queryFn: () => schoolApi.classes(yearId),
    enabled: Boolean(yearId),
  });
}

export function useSaveClass() {
  const invalidate = useInvalidateSchool();
  return useMutation({
    mutationFn: ({ id, body }: { id?: string; body: FormBody }) => schoolApi.saveClass(id, body),
    onSuccess: invalidate,
  });
}

export function useSetClassActive() {
  const invalidate = useInvalidateSchool();
  return useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) => schoolApi.setClassActive(id, active),
    onSuccess: invalidate,
  });
}

export function useStudents(filters: StudentFilters, page: number) {
  return useQuery({
    queryKey: queryKeys.school.students(filters, page),
    queryFn: () => schoolApi.students(filters, page),
    enabled: Boolean(filters.academicYearId),
    placeholderData: keepPreviousData,
  });
}

export function useSaveStudent() {
  const invalidate = useInvalidateSchool();
  return useMutation({
    mutationFn: ({ id, body }: { id?: string; body: FormBody }) => schoolApi.saveStudent(id, body),
    onSuccess: invalidate,
  });
}

export function useSetStudentActive() {
  const invalidate = useInvalidateSchool();
  return useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) => schoolApi.setStudentActive(id, active),
    onSuccess: invalidate,
  });
}

export function useCourseAllocation(yearId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.school.assignments(yearId),
    queryFn: () => schoolApi.assignments(yearId),
    enabled: Boolean(yearId),
  });
}

/** Allocation decides whose syllabus a class's lessons count towards, so progress views refresh too. */
function useInvalidateAllocation() {
  const queryClient = useQueryClient();
  return () => {
    void queryClient.invalidateQueries({ queryKey: queryKeys.school.all });
    void queryClient.invalidateQueries({ queryKey: queryKeys.teacher.all });
    void queryClient.invalidateQueries({ queryKey: queryKeys.records.all });
    void queryClient.invalidateQueries({ queryKey: queryKeys.notifications.all });
  };
}

export function useAssignCourse() {
  const invalidate = useInvalidateAllocation();
  return useMutation({
    mutationFn: (v: { classGroupId: string; syllabusId: string; teacherUserId: string }) =>
      schoolApi.assign(v.classGroupId, v.syllabusId, v.teacherUserId),
    onSuccess: invalidate,
  });
}

export function useUnassignCourse() {
  const invalidate = useInvalidateAllocation();
  return useMutation({ mutationFn: (assignmentId: string) => schoolApi.unassign(assignmentId), onSuccess: invalidate });
}

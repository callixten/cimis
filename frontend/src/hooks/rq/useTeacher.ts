import { useQuery } from '@tanstack/react-query';

import { teacherApi } from '@/lib/api/teacher';
import type { DocumentType } from '@/types';
import { queryKeys } from './keys';

export function useTeacherDashboard() {
  return useQuery({ queryKey: queryKeys.teacher.dashboard, queryFn: teacherApi.dashboard });
}

export function useAssignments() {
  return useQuery({ queryKey: queryKeys.teacher.assignments, queryFn: teacherApi.assignments });
}

export function useSyllabus(assignmentId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.teacher.syllabus(assignmentId ?? ''),
    queryFn: () => teacherApi.syllabus(assignmentId!),
    enabled: Boolean(assignmentId),
  });
}

export function useSchedule() {
  return useQuery({ queryKey: queryKeys.teacher.schedule, queryFn: teacherApi.schedule });
}

export function useDocuments(type: DocumentType | undefined, page: number) {
  return useQuery({
    queryKey: queryKeys.teacher.documents(type, page),
    queryFn: () => teacherApi.documents(type, page),
  });
}

export function useAssessments() {
  return useQuery({ queryKey: queryKeys.teacher.assessments, queryFn: teacherApi.assessments });
}

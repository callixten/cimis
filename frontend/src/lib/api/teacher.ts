import client from './client';
import type {
  Assessment,
  Assignment,
  DocumentType,
  Page,
  PedagogicalDocument,
  ScheduleItem,
  SyllabusProgress,
  TeacherDashboard,
} from '@/types';

/** The teacher workspace. The teacher is always the caller; nothing here takes a teacher id. */
export const teacherApi = {
  dashboard: () => client.get<TeacherDashboard>('/teacher/dashboard').then((r) => r.data),
  assignments: () => client.get<Assignment[]>('/teacher/assignments').then((r) => r.data),
  syllabus: (assignmentId: string) =>
    client.get<SyllabusProgress>(`/teacher/assignments/${assignmentId}/syllabus`).then((r) => r.data),
  schedule: () => client.get<ScheduleItem[]>('/teacher/schedule').then((r) => r.data),
  documents: (type: DocumentType | undefined, page: number) =>
    client
      .get<Page<PedagogicalDocument>>('/teacher/documents', { params: { type, page, size: 20 } })
      .then((r) => r.data),
  assessments: () => client.get<Assessment[]>('/teacher/assessments').then((r) => r.data),
};

import client from './client';
import type { Page } from '@/types';
import type {
  ClassCourses,
  CopyKind,
  CopyResult,
  FormBody,
  SchoolClass,
  SchoolCombinations,
  SchoolLookups,
  SchoolProfile,
  SchoolProfileBody,
  SchoolSummary,
  Staff,
  StaffFilters,
  Student,
  StudentFilters,
} from '@/types/school';

/** Drops empty filters so the URL carries only what narrows the list. */
function params<T extends object>(filters: T, page?: number, size = 20) {
  const entries = Object.entries(filters).filter(([, v]) => v !== undefined && v !== null && v !== '');
  return page === undefined ? Object.fromEntries(entries) : { ...Object.fromEntries(entries), page, size };
}

/**
 * The Head Teacher's own school. No call names a school: the backend takes it from the session
 * (or from the school a System Administrator is viewing as).
 */
export const schoolApi = {
  profile: () => client.get<SchoolProfile>('/school/profile').then((r) => r.data),
  saveProfile: (body: SchoolProfileBody) => client.put<SchoolProfile>('/school/profile', body).then((r) => r.data),
  uploadLogo: (file: File) => {
    const form = new FormData();
    form.append('file', file);
    return client.put('/school/profile/logo', form, { headers: { 'Content-Type': 'multipart/form-data' } });
  },
  deleteLogo: () => client.delete('/school/profile/logo'),
  /** Relative URL for an <img>; the session cookie goes with it. */
  logoUrl: (version: number) => `/api/v1/school/profile/logo?v=${version}`,

  staff: (filters: StaffFilters, page: number) =>
    client.get<Page<Staff>>('/school/teachers', { params: params(filters, page) }).then((r) => r.data),
  saveStaff: (id: string | undefined, body: FormBody) =>
    (id ? client.put<Staff>(`/school/teachers/${id}`, body) : client.post<Staff>('/school/teachers', body)).then(
      (r) => r.data,
    ),
  resetStaffPassword: (id: string, temporaryPassword: string) =>
    client.post<Staff>(`/school/teachers/${id}/reset-password`, { temporaryPassword }).then((r) => r.data),
  setStaffActive: (id: string, active: boolean) =>
    client.post<Staff>(`/school/teachers/${id}/${active ? 'activate' : 'deactivate'}`).then((r) => r.data),

  /** Brings last year's classes or staff into the selected year. */
  copyFromLastYear: (kind: CopyKind) =>
    client.post<CopyResult>(`/school/${kind}/copy-from-last-year`).then((r) => r.data),
  /** Takes a staff member off the selected year's staff; the account stays. */
  leaveYear: (id: string) => client.post<void>(`/school/teachers/${id}/leave-year`).then(() => undefined),
  classes: (academicYearId: string | undefined) =>
    client.get<SchoolClass[]>('/school/classes', { params: params({ academicYearId }) }).then((r) => r.data),
  saveClass: (id: string | undefined, body: FormBody) =>
    (id ? client.put<SchoolClass>(`/school/classes/${id}`, body) : client.post<SchoolClass>('/school/classes', body)).then(
      (r) => r.data,
    ),
  setClassActive: (id: string, active: boolean) =>
    client.post<SchoolClass>(`/school/classes/${id}/${active ? 'activate' : 'deactivate'}`).then((r) => r.data),

  students: (filters: StudentFilters, page: number) =>
    client.get<Page<Student>>('/school/students', { params: params(filters, page) }).then((r) => r.data),
  saveStudent: (id: string | undefined, body: FormBody) =>
    (id ? client.put<Student>(`/school/students/${id}`, body) : client.post<Student>('/school/students', body)).then(
      (r) => r.data,
    ),
  setStudentActive: (id: string, active: boolean) =>
    client.post<Student>(`/school/students/${id}/${active ? 'activate' : 'deactivate'}`).then((r) => r.data),

  assignments: (academicYearId: string | undefined) =>
    client.get<ClassCourses[]>('/school/assignments', { params: params({ academicYearId }) }).then((r) => r.data),
  assign: (classGroupId: string, syllabusId: string, teacherUserId: string) =>
    client.put('/school/assignments', { classGroupId, syllabusId, teacherUserId }),
  unassign: (assignmentId: string) => client.delete(`/school/assignments/${assignmentId}`),

  combinations: () => client.get<SchoolCombinations>('/school/combinations').then((r) => r.data),
  saveCombinations: (combinationIds: string[]) =>
    client.put<SchoolCombinations>('/school/combinations', { combinationIds }).then((r) => r.data),

  lookups: () => client.get<SchoolLookups>('/school/lookups').then((r) => r.data),
  summary: () => client.get<SchoolSummary>('/school/summary').then((r) => r.data),
};

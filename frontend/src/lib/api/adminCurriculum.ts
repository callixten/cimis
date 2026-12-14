import client from './client';
import type {
  AcademicKind,
  AcademicYear,
  BulkLessonsBody,
  CalendarBreak,
  Combination,
  CurriculumKind,
  CurriculumVersion,
  Grade,
  Level,
  Outcome,
  Pathway,
  Subject,
  Syllabus,
  SyllabusTree,
  Term,
  Topic,
  Unit,
} from '@/types/admin';

/** POST to create, PUT to edit: every admin form saves through this. */
function save<T>(path: string, id: string | undefined, body: unknown) {
  return (id ? client.put<T>(`${path}/${id}`, body) : client.post<T>(path, body)).then((r) => r.data);
}

export const adminAcademicApi = {
  years: () => client.get<AcademicYear[]>('/admin/academic/years').then((r) => r.data),
  openYear: (id: string) => client.post<AcademicYear>(`/admin/academic/years/${id}/open`).then((r) => r.data),
  /** The years the header switch offers: current and closed, newest first. Every role. */
  selectableYears: () => client.get<AcademicYear[]>('/academic-years').then((r) => r.data),
  terms: (yearId: string) => client.get<Term[]>(`/admin/academic/years/${yearId}/terms`).then((r) => r.data),
  breaks: (termId: string) =>
    client.get<CalendarBreak[]>(`/admin/academic/terms/${termId}/breaks`).then((r) => r.data),
  levels: () => client.get<Level[]>('/admin/academic/levels').then((r) => r.data),
  grades: () => client.get<Grade[]>('/admin/academic/grades').then((r) => r.data),
  subjects: () => client.get<Subject[]>('/admin/academic/subjects').then((r) => r.data),
  pathways: () => client.get<Pathway[]>('/admin/academic/pathways').then((r) => r.data),
  combinations: () => client.get<Combination[]>('/admin/academic/combinations').then((r) => r.data),
  save: <T>(kind: AcademicKind, id: string | undefined, body: unknown) =>
    save<T>(`/admin/academic/${kind}`, id, body),
  setActive: (kind: AcademicKind, id: string, active: boolean) =>
    client.post<void>(`/admin/academic/${kind}/${id}/${active ? 'activate' : 'deactivate'}`).then(() => undefined),
};

export const adminCurriculumApi = {
  versions: () => client.get<CurriculumVersion[]>('/admin/curriculum/versions').then((r) => r.data),
  syllabi: (versionId: string) =>
    client.get<Syllabus[]>(`/admin/curriculum/versions/${versionId}/syllabi`).then((r) => r.data),
  tree: (syllabusId: string) =>
    client.get<SyllabusTree>(`/admin/curriculum/syllabi/${syllabusId}/tree`).then((r) => r.data),
  save: <T extends CurriculumVersion | Syllabus | Unit | Topic | Outcome>(
    kind: CurriculumKind,
    id: string | undefined,
    body: unknown,
  ) => save<T>(`/admin/curriculum/${kind}`, id, body),
  /** Several lessons (topics) for one unit, numbered after its last lesson. All or none. */
  bulkTopics: (unitId: string, body: BulkLessonsBody) =>
    client.post<Topic[]>(`/admin/curriculum/units/${unitId}/topics/bulk`, body).then((r) => r.data),
  setActive: (kind: CurriculumKind, id: string, active: boolean) =>
    client.post<void>(`/admin/curriculum/${kind}/${id}/${active ? 'activate' : 'deactivate'}`).then(() => undefined),
};

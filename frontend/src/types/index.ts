/**
 * Wire types, mirroring the backend DTOs (rw.cimis.*.dto). Dates are ISO strings: `YYYY-MM-DD`
 * for business dates, full ISO instants for timestamps.
 */

export type Role =
  | 'SYSTEM_ADMIN'
  | 'NATIONAL_ADMIN'
  | 'DISTRICT_ADMIN'
  | 'SECTOR_ADMIN'
  | 'HEAD_TEACHER'
  | 'TEACHER';

export type OrgLevel = 'NATIONAL' | 'DISTRICT' | 'SECTOR' | 'SCHOOL';

/** The level a System Administrator is viewing as (backend ViewAsDto). */
export interface ViewAs {
  level: OrgLevel;
  /** Null for the national level. */
  orgId: string | null;
  orgName: string;
  effectiveRole: Role;
  effectiveRoleLabel: string;
}

export interface AuthUser {
  id: string;
  username: string;
  fullName: string;
  role: Role;
  roleLabel: string;
  mustChangePassword: boolean;
  districtId: string | null;
  districtName: string | null;
  sectorId: string | null;
  sectorName: string | null;
  schoolId: string | null;
  schoolName: string | null;
  /** Set only while a System Administrator is viewing as another level. */
  viewAs: ViewAs | null;
}

export interface ApiError {
  status: number;
  error: string;
  message: string;
  path?: string;
  validationErrors?: Record<string, string> | null;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export type LevelBand = 'NURSERY' | 'P1_P3' | 'P4_P6' | 'S1_S3' | 'S4_S6' | 'TVET';
export type ProgressStatus = 'ON_TRACK' | 'AT_RISK' | 'BEHIND';
export type TopicStatus = 'COMPLETED' | 'IN_PROGRESS' | 'NOT_STARTED';
export type Severity = 'URGENT' | 'WARNING' | 'INFO' | 'SUCCESS';
export type TeachingRecordStatus = 'SUBMITTED' | 'VALIDATED' | 'REJECTED';
export type DocumentType = 'LESSON_PLAN' | 'UNIT_PLAN' | 'SCHEME_OF_WORK' | 'ASSESSMENT' | 'TEACHING_NOTES';
export type AssessmentKind = 'FORMATIVE' | 'MID_TERM' | 'PRACTICAL' | 'END_OF_TERM';

export interface Forecast {
  remainingPeriods: number;
  averagePeriodsPerWeek: number;
  weeksNeeded: number | null;
  teachingWeeksRemaining: number;
  forecastCompletionDate: string | null;
  deadline: string;
  forecastable: boolean;
  status: ProgressStatus;
  statusLabel: string;
}

export interface AssignmentProgress {
  assignmentId: string;
  classGroupName: string;
  gradeCode: string;
  gradeName: string;
  levelBand: LevelBand;
  subjectId: string;
  subjectName: string;
  periodsPerWeek: number;
  plannedPeriods: number;
  completedPeriods: number;
  pendingPeriods: number;
  percent: number;
  topicsCompleted: number;
  topicsInProgress: number;
  topicsTotal: number;
  plannedWeeks: number;
  weeksCovered: number;
  forecast: Forecast;
}

export interface TopicProgress {
  topicId: string;
  unitNo: number;
  unitTitle: string;
  topicNo: number;
  title: string;
  plannedPeriods: number;
  completedPeriods: number;
  pendingPeriods: number;
  plannedWeeks: number;
  weeksCovered: number;
  percent: number;
  status: TopicStatus;
}

export interface SyllabusProgress {
  termName: string;
  summary: AssignmentProgress;
  topics: TopicProgress[];
}

export interface Notification {
  id: string;
  severity: Severity;
  title: string;
  body: string;
  linkPath: string | null;
  createdAt: string;
  read: boolean;
}

export interface TeacherDashboard {
  termName: string;
  academicYearName: string;
  termStart: string;
  termEnd: string;
  currentWeek: number;
  totalWeeks: number;
  weeksRemaining: number;
  termElapsedPercent: number;
  syllabusCoveragePercent: number;
  plannedPeriods: number;
  completedPeriods: number;
  pendingPeriods: number;
  topicsCompleted: number;
  topicsInProgress: number;
  topicsTotal: number;
  unreadAlerts: number;
  overallStatus: ProgressStatus;
  assignments: AssignmentProgress[];
  recentAlerts: Notification[];
}

export interface Assignment {
  assignmentId: string;
  classGroupName: string;
  gradeCode: string;
  gradeName: string;
  levelBand: LevelBand;
  subjectId: string;
  subjectName: string;
  periodsPerWeek: number;
}

export interface ScheduleItem {
  assignmentId: string;
  topicId: string;
  topicTitle: string;
  subjectName: string;
  gradeName: string;
  classGroupName: string;
  levelBand: LevelBand;
  teachingWeek: number;
  plannedStart: string | null;
  daysUntil: number | null;
  topicStatus: TopicStatus;
}

export interface PedagogicalDocument {
  id: string;
  docType: DocumentType;
  docTypeLabel: string;
  title: string;
  status: 'DRAFT' | 'FINAL';
  updatedAt: string;
  subjectName: string | null;
  classGroupName: string | null;
}

export interface Assessment {
  id: string;
  kind: AssessmentKind;
  kindLabel: string;
  title: string;
  scheduledOn: string;
  daysLeft: number;
  preparationPercent: number;
  classGroupName: string | null;
  subjectName: string | null;
}

export interface TeachingRecord {
  id: string;
  assignmentId: string;
  taughtOn: string;
  periods: number;
  contentCovered: string;
  remarks: string | null;
  status: TeachingRecordStatus;
  rejectionReason: string | null;
  submittedAt: string;
  reviewedAt: string | null;
  teacherName: string;
  reviewerName: string | null;
  classGroupName: string;
  gradeName: string;
  subjectName: string;
  unitNo: number;
  topicNo: number;
  topicTitle: string;
}

export interface CreateTeachingRecord {
  assignmentId: string;
  topicId: string;
  taughtOn: string;
  periods: number;
  contentCovered: string;
  remarks?: string;
}

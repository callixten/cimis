/**
 * Wire types of the System Administrator panel, mirroring rw.cimis.admin.dto.
 */
import type { LevelBand, OrgLevel, Role } from './index';

export type EntityState = 'ACTIVE' | 'INACTIVE';
export type CurriculumStatus = 'DRAFT' | 'PUBLISHED' | 'RETIRED';
export type OutcomeKind = 'KNOWLEDGE' | 'SKILL' | 'ATTITUDE';
export type UnitLevel = Exclude<OrgLevel, 'NATIONAL'>;
/** The organisation tables of the admin panel; provinces are read-only reference data. */
export type OrgUnitKind = 'PROVINCE' | UnitLevel;

export interface AdminUser {
  id: string;
  username: string;
  fullName: string;
  email: string | null;
  phone: string | null;
  role: Role;
  roleLabel: string;
  active: boolean;
  mustChangePassword: boolean;
  locked: boolean;
  lastLoginAt: string | null;
  districtId: string | null;
  districtName: string | null;
  sectorId: string | null;
  sectorName: string | null;
  schoolId: string | null;
  schoolName: string | null;
}

/** A bulk password reset: every active account of one level, optionally within a district. */
export interface BulkResetBody {
  role: Role;
  districtId: string | null;
  temporaryPassword: string;
  mustChange: boolean;
}

export interface UserFilters {
  q?: string;
  role?: Role | '';
  state?: EntityState | '';
  districtId?: string;
  sectorId?: string;
  schoolId?: string;
}

export interface UserBody {
  fullName: string;
  email?: string | null;
  phone?: string | null;
  role: Role;
  districtId?: string | null;
  sectorId?: string | null;
  schoolId?: string | null;
}

export interface CreateUserBody extends UserBody {
  username: string;
  temporaryPassword: string;
}

export interface RoleInfo {
  role: Role;
  label: string;
  scopeLevel: OrgLevel;
  responsibilities: string;
  activeUsers: number;
}

/** A unit with its address: the slots above its level are filled, its own and lower ones null. */
export interface OrgUnit {
  id: string;
  code: string;
  name: string;
  provinceId: string | null;
  provinceName: string | null;
  districtId: string | null;
  districtName: string | null;
  sectorId: string | null;
  sectorName: string | null;
  active: boolean;
}

export interface OrgUnitFilters {
  q?: string;
  provinceId?: string;
  districtId?: string;
  sectorId?: string;
}

export interface OrgUnitBody {
  code: string;
  name: string;
  /** The province of a district, the district of a sector, the sector of a school. */
  parentId: string;
}

export interface OrgOption {
  id: string;
  code: string;
  name: string;
}

/** PLANNED: being prepared, not selectable. CURRENT: the open year. CLOSED: an earlier year. */
export type YearStatus = 'PLANNED' | 'CURRENT' | 'CLOSED';

export interface AcademicYear {
  id: string;
  name: string;
  startDate: string;
  endDate: string;
  status: YearStatus;
  active: boolean;
}

export interface Term {
  id: string;
  academicYearId: string;
  termNo: number;
  name: string;
  startDate: string;
  endDate: string;
  active: boolean;
}

export interface CalendarBreak {
  id: string;
  termId: string;
  name: string;
  startDate: string;
  endDate: string;
  active: boolean;
}

export interface Grade {
  id: string;
  code: string;
  name: string;
  levelId: string;
  levelName: string;
  levelBand: LevelBand;
  sortOrder: number;
  active: boolean;
}

/** An education level; with combinations, each of its classes follows one. */
export interface Level {
  id: string;
  code: string;
  name: string;
  sortOrder: number;
  hasCombinations: boolean;
  grades: number;
  pathways: number;
  schools: number;
  active: boolean;
}

export interface Pathway {
  id: string;
  code: string;
  name: string;
  levelId: string;
  levelName: string;
  sortOrder: number;
  combinations: number;
  active: boolean;
}

export interface Combination {
  id: string;
  pathwayId: string;
  pathwayName: string | null;
  levelId: string | null;
  levelName: string | null;
  code: string;
  name: string;
  active: boolean;
}

export interface Subject {
  id: string;
  code: string;
  name: string;
  active: boolean;
}

export type AcademicKind =
  | 'years'
  | 'terms'
  | 'breaks'
  | 'levels'
  | 'grades'
  | 'subjects'
  | 'pathways'
  | 'combinations';
export type CurriculumKind = 'versions' | 'syllabi' | 'units' | 'topics' | 'outcomes';

export interface CurriculumVersion {
  id: string;
  code: string;
  name: string;
  effectiveFrom: string;
  status: CurriculumStatus;
  active: boolean;
}

export interface Syllabus {
  id: string;
  curriculumVersionId: string;
  gradeId: string;
  gradeName: string;
  subjectId: string;
  subjectName: string;
  periodsPerWeek: number;
  /** Null: common to every class of the grade. */
  combinationId: string | null;
  combinationCode: string | null;
  active: boolean;
}

export interface Unit {
  id: string;
  syllabusId: string;
  unitNo: number;
  title: string;
  keyCompetence: string | null;
  active: boolean;
}

export interface Topic {
  id: string;
  unitId: string;
  topicNo: number;
  title: string;
  plannedPeriods: number;
  plannedTermNo: number;
  active: boolean;
}

export interface Outcome {
  id: string;
  topicId: string;
  seqNo: number;
  kind: OutcomeKind;
  description: string;
  active: boolean;
}

/** Several lessons for one unit at once, all in one term. */
export interface BulkLessonsBody {
  plannedTermNo: number;
  lessons: { title: string; plannedPeriods: number }[];
}

export interface SyllabusTree {
  syllabus: Syllabus;
  units: { unit: Unit; topics: { topic: Topic; outcomes: Outcome[] }[] }[];
}

export interface Setting {
  key: string;
  label: string;
  description: string;
  type: 'INTEGER' | 'DECIMAL';
  value: string;
  defaultValue: string;
  min: string;
  max: string;
  updatedAt: string | null;
}

export interface RuntimeInfo {
  businessZone: string;
  businessDate: string;
  sessionLifetimeSeconds: number;
  maxFailedLogins: number;
  lockoutSeconds: number;
  schemaVersion: string | null;
  activeProfiles: string[];
}

export interface Settings {
  settings: Setting[];
  runtime: RuntimeInfo;
}

export interface SystemStatus {
  databaseUp: boolean;
  databaseVersion: string | null;
  schemaVersion: string | null;
  businessDate: string;
  serverTime: string;
  activeUsers: number;
  lockedUsers: number;
  usersAwaitingPasswordChange: number;
  activeDistricts: number;
  activeSectors: number;
  activeSchools: number;
  recordsAwaitingValidation: number;
  recordsValidated: number;
  recordsRejected: number;
  auditRecordsToday: number;
}

export interface AuditRecord {
  id: string;
  occurredAt: string;
  actorUserId: string | null;
  actorUsername: string | null;
  actorName: string | null;
  action: string;
  entityType: string;
  entityId: string | null;
  detail: string | null;
}

export interface AuditFilters {
  actor?: string;
  action?: string;
  entityType?: string;
  from?: string;
  to?: string;
}

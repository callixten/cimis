/** What a Head Teacher / DOS manages inside their own school. Mirrors rw.cimis.school.dto. */

export type Ownership = 'PUBLIC' | 'GOVERNMENT_AIDED' | 'PRIVATE';
export type StaffPosition = 'HEAD_TEACHER' | 'DOS' | 'TEACHER';

export interface SchoolLeader {
  id: string;
  position: StaffPosition;
  positionLabel: string;
  fullName: string;
  phone: string | null;
  email: string | null;
}

export interface SchoolProfile {
  id: string;
  code: string;
  name: string;
  provinceName: string | null;
  districtName: string | null;
  sectorName: string | null;
  phone: string | null;
  email: string | null;
  poBox: string | null;
  motto: string | null;
  ownership: Ownership | null;
  /** The education levels the school offers, and their names in order. */
  levelIds: string[];
  levels: string[];
  hasLogo: boolean;
  leaders: SchoolLeader[];
}

export interface SchoolProfileBody {
  name: string;
  phone: string | null;
  email: string | null;
  poBox: string | null;
  motto: string | null;
  ownership: Ownership | null;
  levelIds: string[];
}

export interface Staff {
  id: string;
  username: string;
  fullName: string;
  email: string | null;
  phone: string | null;
  position: StaffPosition;
  positionLabel: string;
  active: boolean;
  mustChangePassword: boolean;
  lastLoginAt: string | null;
}

export interface StaffFilters {
  q?: string;
  position?: StaffPosition;
}

export interface SchoolClass {
  id: string;
  name: string;
  academicYearId: string;
  gradeId: string;
  gradeCode: string;
  gradeName: string;
  levelId: string;
  levelName: string;
  combinationId: string | null;
  combinationCode: string | null;
  combinationName: string | null;
  students: number;
  assignments: number;
  active: boolean;
}

export interface Student {
  id: string;
  studentCode: string;
  fullName: string;
  sex: 'M' | 'F';
  dateOfBirth: string | null;
  guardianPhone: string | null;
  classGroupId: string | null;
  classGroupName: string | null;
  active: boolean;
}

export interface StudentFilters {
  academicYearId?: string;
  q?: string;
  classGroupId?: string;
}

export interface CourseRow {
  syllabusId: string;
  subjectCode: string;
  subjectName: string;
  periodsPerWeek: number;
  assignmentId: string | null;
  teacherId: string | null;
  teacherName: string | null;
}

export interface ClassCourses {
  classGroupId: string;
  className: string;
  gradeName: string;
  combinationCode: string | null;
  courses: CourseRow[];
}

export interface LookupOption {
  id: string;
  code: string;
  name: string;
}

/** What "Copy from last year" did. */
export interface CopyResult {
  fromYear: string;
  toYear: string;
  copied: number;
  skipped: number;
}

/** What "Copy from last year" can bring forward. */
export type CopyKind = 'classes' | 'teachers';

export interface SchoolLookups {
  currentYearId: string;
  years: LookupOption[];
  /** Active education levels, in order. */
  levels: LevelOption[];
  grades: GradeOption[];
  teachers: LookupOption[];
  /** The combinations the school offers. */
  combinations: CombinationOption[];
}

export interface LevelOption extends LookupOption {
  hasCombinations: boolean;
}

export interface GradeOption extends LookupOption {
  levelId: string;
}

export interface CombinationOption extends LookupOption {
  pathwayName: string;
  levelId: string;
}

export interface OfferedCombination {
  id: string;
  code: string;
  name: string;
  offered: boolean;
  /** Active classes following it; they block removing it. */
  classes: number;
}

export interface SchoolCombinations {
  levels: {
    levelId: string;
    name: string;
    schoolOffersLevel: boolean;
    pathways: { id: string; code: string; name: string; combinations: OfferedCombination[] }[];
  }[];
}

export interface SchoolSummary {
  teachers: number;
  classes: number;
  students: number;
  unassignedCourses: number;
}

/** A create-or-edit body as FormDialog sends it. */
export type FormBody = Record<string, string | number | null>;

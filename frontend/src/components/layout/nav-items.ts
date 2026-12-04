import {
  Activity,
  Bell,
  BookOpenCheck,
  Building2,
  CalendarDays,
  CalendarRange,
  ClipboardCheck,
  FileText,
  KeyRound,
  LayoutDashboard,
  Library,
  PencilLine,
  ShieldCheck,
  SlidersHorizontal,
  Users,
  type LucideIcon,
} from 'lucide-react';

import type { Role } from '@/types';

export type SectionKey = 'overview' | 'teaching' | 'planning' | 'school' | 'alerts' | 'admin';

export const NAV_SECTIONS: { key: SectionKey; label: string }[] = [
  { key: 'overview', label: 'Overview' },
  { key: 'teaching', label: 'Teaching' },
  { key: 'planning', label: 'Planning' },
  { key: 'school', label: 'School' },
  { key: 'alerts', label: 'Alerts' },
  { key: 'admin', label: 'Administration' },
];

export interface NavItem {
  href: string;
  label: string;
  /** Shorter label for the phone bottom bar. */
  short: string;
  icon: LucideIcon;
  section: SectionKey;
  /** Who sees it. Cosmetic only: the backend's route table decides access. */
  roles: Role[] | 'all';
  /** In the phone bottom bar; the rest live behind More. */
  primary?: boolean;
  /** Shows the unread-notification count. */
  unreadBadge?: boolean;
  /** One line under the label where the item is shown as a tile (the admin overview). */
  description?: string;
}

/** The six teacher screens of proposal section 11, plus recording and validation (workflow 4-5). */
export const NAV_ITEMS: NavItem[] = [
  { href: '/dashboard', label: 'Dashboard', short: 'Home', icon: LayoutDashboard, section: 'overview', roles: 'all', primary: true },

  { href: '/syllabus', label: 'Syllabus Tracker', short: 'Syllabus', icon: BookOpenCheck, section: 'teaching', roles: ['TEACHER'], primary: true },
  { href: '/record', label: 'Record a lesson', short: 'Record', icon: PencilLine, section: 'teaching', roles: ['TEACHER'], primary: true },
  { href: '/schedule', label: 'Schedule & Topics', short: 'Schedule', icon: CalendarDays, section: 'teaching', roles: ['TEACHER'], primary: true },

  { href: '/documents', label: 'My Documents', short: 'Docs', icon: FileText, section: 'planning', roles: ['TEACHER'] },
  { href: '/assessments', label: 'Assessment Planner', short: 'Assess', icon: ClipboardCheck, section: 'planning', roles: ['TEACHER'] },

  { href: '/validation', label: 'Validate lessons', short: 'Validate', icon: ShieldCheck, section: 'school', roles: ['HEAD_TEACHER'], primary: true },

  { href: '/notifications', label: 'Notifications', short: 'Alerts', icon: Bell, section: 'alerts', roles: 'all', primary: true, unreadBadge: true },
];

/**
 * The System Administrator panel. Shown by the real role, so the panel stays in the menu while
 * the administrator views the system as a National, District, Sector or School user.
 */
export const ADMIN_NAV_ITEMS: NavItem[] = [
  { href: '/admin/users', label: 'Accounts', short: 'Accounts', icon: Users, section: 'admin', roles: ['SYSTEM_ADMIN'], description: 'Create accounts, assign roles and scope, reset passwords' },
  { href: '/admin/roles', label: 'Roles', short: 'Roles', icon: KeyRound, section: 'admin', roles: ['SYSTEM_ADMIN'], description: 'What each role does and how many people hold it' },
  { href: '/admin/organisation', label: 'Organisation', short: 'Org', icon: Building2, section: 'admin', roles: ['SYSTEM_ADMIN'], description: 'Districts, sectors and schools' },
  { href: '/admin/calendar', label: 'Academic calendar', short: 'Calendar', icon: CalendarRange, section: 'admin', roles: ['SYSTEM_ADMIN'], description: 'Academic years, terms, breaks, grades and subjects' },
  { href: '/admin/curriculum', label: 'Curriculum data', short: 'Curriculum', icon: Library, section: 'admin', roles: ['SYSTEM_ADMIN'], description: 'Versions, syllabi, units, topics and learning outcomes' },
  { href: '/admin/settings', label: 'Configuration', short: 'Config', icon: SlidersHorizontal, section: 'admin', roles: ['SYSTEM_ADMIN'], description: 'Forecast settings and runtime facts' },
  { href: '/admin/system', label: 'System & audit', short: 'System', icon: Activity, section: 'admin', roles: ['SYSTEM_ADMIN'], description: 'Health, caches, sessions and the audit log' },
];

/**
 * @param role the effective role (the viewed level's while viewing as one)
 * @param isSystemAdmin whether the real role is System Administrator
 */
export function navItemsFor(role: Role | undefined, isSystemAdmin = false): NavItem[] {
  if (!role) return [];
  const own = NAV_ITEMS.filter((item) => item.roles === 'all' || item.roles.includes(role));
  return isSystemAdmin ? [...own, ...ADMIN_NAV_ITEMS] : own;
}

export function isCurrent(item: NavItem, pathname: string): boolean {
  return pathname === item.href || pathname.startsWith(`${item.href}/`);
}

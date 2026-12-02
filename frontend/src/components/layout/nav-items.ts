import {
  Bell,
  BookOpenCheck,
  CalendarDays,
  ClipboardCheck,
  FileText,
  LayoutDashboard,
  PencilLine,
  ShieldCheck,
  type LucideIcon,
} from 'lucide-react';

import type { Role } from '@/types';

export type SectionKey = 'overview' | 'teaching' | 'planning' | 'school' | 'alerts';

export const NAV_SECTIONS: { key: SectionKey; label: string }[] = [
  { key: 'overview', label: 'Overview' },
  { key: 'teaching', label: 'Teaching' },
  { key: 'planning', label: 'Planning' },
  { key: 'school', label: 'School' },
  { key: 'alerts', label: 'Alerts' },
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

export function navItemsFor(role: Role | undefined): NavItem[] {
  if (!role) return [];
  return NAV_ITEMS.filter((item) => item.roles === 'all' || item.roles.includes(role));
}

export function isCurrent(item: NavItem, pathname: string): boolean {
  return pathname === item.href || pathname.startsWith(`${item.href}/`);
}

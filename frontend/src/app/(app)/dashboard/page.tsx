'use client';

import { AdminOverview } from '@/components/admin/AdminOverview';
import { useAuth } from '@/context/AuthContext';
import { HeadTeacherDashboard } from './HeadTeacherDashboard';
import { MonitorDashboard } from './MonitorDashboard';
import { TeacherDashboard } from './TeacherDashboard';

/**
 * One URL, one dashboard per role (proposal section 4). A System Administrator viewing as a
 * level sees that level's dashboard; otherwise the administration overview.
 */
export default function DashboardPage() {
  const { effectiveRole } = useAuth();
  if (effectiveRole === 'TEACHER') return <TeacherDashboard />;
  if (effectiveRole === 'HEAD_TEACHER') return <HeadTeacherDashboard />;
  if (effectiveRole === 'SYSTEM_ADMIN') return <AdminOverview />;
  return <MonitorDashboard />;
}

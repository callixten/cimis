'use client';

import { useAuth } from '@/context/AuthContext';
import { HeadTeacherDashboard } from './HeadTeacherDashboard';
import { MonitorDashboard } from './MonitorDashboard';
import { TeacherDashboard } from './TeacherDashboard';

/** One URL, one dashboard per role (proposal section 4). */
export default function DashboardPage() {
  const { user } = useAuth();
  if (user?.role === 'TEACHER') return <TeacherDashboard />;
  if (user?.role === 'HEAD_TEACHER') return <HeadTeacherDashboard />;
  return <MonitorDashboard />;
}

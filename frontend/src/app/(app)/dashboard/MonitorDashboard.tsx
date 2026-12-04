'use client';

import { Card, CardContent, CardDescription, CardHeader, CardTitle, Empty } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';

/**
 * National, district and sector administrators, and the system administrator.
 *
 * <p>Placeholder in this skeleton. The drill-down (national → district → sector → school →
 * teacher) reuses ProgressService per assignment and aggregates upward, scoped by OrgScopeService.
 */
export function MonitorDashboard() {
  const { user, viewAs } = useAuth();
  const scope = viewAs?.orgName ?? user?.districtName ?? user?.sectorName ?? 'National';

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-xl font-semibold text-slate-900">{scope} overview</h1>
        <p className="text-sm text-slate-500">{viewAs?.effectiveRoleLabel ?? user?.roleLabel}</p>
      </div>
      <Card>
        <CardHeader>
          <CardTitle>Curriculum implementation</CardTitle>
          <CardDescription>Coverage and forecasts across the schools in your area.</CardDescription>
        </CardHeader>
        <CardContent>
          <Empty
            title="Area dashboards come next"
            hint="School, sector, district and national roll-ups of the same validated-lesson figures teachers see."
          />
        </CardContent>
      </Card>
    </div>
  );
}

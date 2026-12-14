'use client';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent } from '@/components/ui';
import { VersionsCard } from './VersionsCard';

/** Curriculum versions only: a subject's units and lessons live under Academic settings → Subjects. */
export default function AdminCurriculumPage() {
  return (
    <div className="space-y-4">
      <PageHeader
        title="Curriculum versions"
        description="Draft, publish and retire curriculum versions. Build each subject's units and lessons under Academic settings → Subjects, units & lessons."
      />
      <Card>
        <CardContent className="pt-4">
          <VersionsCard />
        </CardContent>
      </Card>
    </div>
  );
}

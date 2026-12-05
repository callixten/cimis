'use client';

import { useState } from 'react';

import { PageHeader } from '@/components/layout/PageHeader';
import { YearSelect } from '@/components/school/YearSelect';
import { Empty, ErrorState, SkeletonCards } from '@/components/ui';
import { useCourseAllocation, useSchoolLookups } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import { ClassCoursesCard } from './ClassCoursesCard';

export default function SchoolCoursesPage() {
  const [yearId, setYearId] = useState<string>();
  const lookups = useSchoolLookups();
  const allocation = useCourseAllocation(yearId);
  const teachers = lookups.data?.teachers ?? [];

  return (
    <div className="space-y-4">
      <PageHeader
        title="Course allocation"
        description="Choose who teaches each course of each class. Courses and their periods per week come from the national curriculum."
        actions={<YearSelect value={yearId} onChange={setYearId} />}
      />
      {allocation.isLoading || !yearId ? (
        <SkeletonCards />
      ) : allocation.isError ? (
        <ErrorState message={errorMessage(allocation.error, 'Could not load the allocation')} onRetry={() => void allocation.refetch()} />
      ) : allocation.data && allocation.data.length > 0 ? (
        <div className="space-y-4">
          {teachers.length === 0 ? (
            <p className="rounded-md bg-amber-50 p-3 text-sm text-amber-800">
              Your school has no active teachers yet. Register them on the Teachers screen first.
            </p>
          ) : null}
          {allocation.data.map((group) => (
            <ClassCoursesCard key={group.classGroupId} group={group} teachers={teachers} />
          ))}
        </div>
      ) : (
        <Empty title="No classes this year" hint="Create the classes of this academic year on the Classes screen." />
      )}
    </div>
  );
}

'use client';

import { PageHeader } from '@/components/layout/PageHeader';
import { RecordLessonForm } from './RecordLessonForm';
import { MyRecords } from './MyRecords';

/**
 * Workflow step 4: the teacher records a lesson actually taught. It counts towards progress once
 * the Head Teacher / DOS validates it (step 5).
 */
export default function RecordPage() {
  return (
    <div className="space-y-4">
      <PageHeader
        title="Record a lesson"
        description="What you taught, when, and for how many periods. Your head teacher validates it."
      />
      <div className="grid gap-4 lg:grid-cols-[minmax(0,1fr)_minmax(0,1.2fr)]">
        <RecordLessonForm />
        <MyRecords />
      </div>
    </div>
  );
}

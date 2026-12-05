'use client';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent } from '@/components/ui';
import { TermCalendarCard } from './TermCalendarCard';

export default function AdminCalendarPage() {
  return (
    <>
      <PageHeader
        title="Academic calendar"
        description="Years, terms and breaks decide the teaching days that pace is measured in."
      />
      <Card>
        <CardContent className="pt-4">
          <TermCalendarCard />
        </CardContent>
      </Card>
    </>
  );
}

'use client';

import { useState } from 'react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent, Tabs } from '@/components/ui';
import { CataloguesCard } from './CataloguesCard';
import { TermCalendarCard } from './TermCalendarCard';

type Tab = 'calendar' | 'catalogues';

export default function AdminCalendarPage() {
  const [tab, setTab] = useState<Tab>('calendar');
  return (
    <>
      <PageHeader
        title="Academic calendar"
        description="Years, terms and breaks decide the teaching days that pace is measured in. Grades and subjects make up the syllabi."
      />
      <Card>
        <Tabs
          tabs={[
            { id: 'calendar', label: 'Years, terms & breaks' },
            { id: 'catalogues', label: 'Grades & subjects' },
          ]}
          active={tab}
          onChange={setTab}
        />
        <CardContent className="pt-4">{tab === 'calendar' ? <TermCalendarCard /> : <CataloguesCard />}</CardContent>
      </Card>
    </>
  );
}

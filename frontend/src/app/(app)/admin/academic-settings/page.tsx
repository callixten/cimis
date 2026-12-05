'use client';

import { useState } from 'react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent, Tabs } from '@/components/ui';
import { CataloguesCard } from './CataloguesCard';
import { LevelsCard } from './LevelsCard';
import { PathwaysCard } from './PathwaysCard';

type Tab = 'levels' | 'catalogues' | 'pathways';

/** The national structure every school and syllabus is built on: levels, grades, subjects, pathways. */
export default function AcademicSettingsPage() {
  const [tab, setTab] = useState<Tab>('levels');
  return (
    <>
      <PageHeader
        title="Academic settings"
        description="Levels hold grades and pathways; grades and subjects make up the syllabi; at levels with combinations, every class follows one."
      />
      <Card>
        <Tabs
          tabs={[
            { id: 'levels', label: 'Levels' },
            { id: 'catalogues', label: 'Grades & subjects' },
            { id: 'pathways', label: 'Pathways & combinations' },
          ]}
          active={tab}
          onChange={setTab}
        />
        <CardContent className="pt-4">
          {tab === 'levels' ? <LevelsCard /> : tab === 'catalogues' ? <CataloguesCard /> : <PathwaysCard />}
        </CardContent>
      </Card>
    </>
  );
}

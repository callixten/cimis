'use client';

import { useState } from 'react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent, Tabs } from '@/components/ui';
import { GradesCard } from './GradesCard';
import { LevelsCard } from './LevelsCard';
import { PathwaysCard } from './PathwaysCard';
import { SubjectsCard } from './SubjectsCard';

type Tab = 'levels' | 'grades' | 'subjects' | 'pathways';

const PANELS: Record<Tab, () => React.ReactNode> = {
  levels: () => <LevelsCard />,
  grades: () => <GradesCard />,
  subjects: () => <SubjectsCard />,
  pathways: () => <PathwaysCard />,
};

/** The national structure every school and syllabus is built on: levels, grades, subjects, pathways. */
export default function AcademicSettingsPage() {
  const [tab, setTab] = useState<Tab>('levels');
  return (
    <>
      <PageHeader
        title="Academic settings"
        description="Levels hold grades and pathways. Each subject is taught in grades, and each subject-grade has its units and lessons. At levels with combinations, every class follows one."
      />
      <Card>
        <Tabs
          tabs={[
            { id: 'levels', label: 'Levels' },
            { id: 'grades', label: 'Grades' },
            { id: 'subjects', label: 'Subjects, units & lessons' },
            { id: 'pathways', label: 'Pathways & combinations' },
          ]}
          active={tab}
          onChange={setTab}
        />
        <CardContent className="pt-4">
          {PANELS[tab]()}
        </CardContent>
      </Card>
    </>
  );
}

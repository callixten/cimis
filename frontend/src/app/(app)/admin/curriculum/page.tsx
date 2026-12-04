'use client';

import { useState } from 'react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent } from '@/components/ui';
import { SyllabusTree } from './SyllabusTree';
import { VersionsAndSyllabi } from './VersionsAndSyllabi';

export default function AdminCurriculumPage() {
  const [versionId, setVersionId] = useState<string>();
  const [syllabusId, setSyllabusId] = useState<string>();

  return (
    <div className="space-y-4">
      <PageHeader
        title="Curriculum data"
        description="Versions, syllabi, units, topics and learning outcomes. Planned periods drive every coverage figure."
      />
      <Card>
        <CardContent className="pt-4">
          <VersionsAndSyllabi
            versionId={versionId}
            onVersion={(id) => {
              setVersionId(id);
              setSyllabusId(undefined);
            }}
            syllabusId={syllabusId}
            onSyllabus={setSyllabusId}
          />
        </CardContent>
      </Card>
      {syllabusId ? <SyllabusTree syllabusId={syllabusId} /> : null}
    </div>
  );
}

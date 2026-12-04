'use client';

import { useState } from 'react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent, Tabs } from '@/components/ui';
import type { OrgUnitKind } from '@/types/admin';
import { OrgUnitsCard } from './OrgUnitsCard';

const TABS: { id: OrgUnitKind; label: string }[] = [
  { id: 'PROVINCE', label: 'Provinces' },
  { id: 'DISTRICT', label: 'Districts' },
  { id: 'SECTOR', label: 'Sectors' },
  { id: 'SCHOOL', label: 'Schools' },
];

export default function AdminOrganisationPage() {
  const [tab, setTab] = useState<OrgUnitKind>('SCHOOL');
  return (
    <>
      <PageHeader
        title="Organisation"
        description="Rwanda's provinces, districts and sectors, and the schools in them. A unit with active units or accounts under it cannot be deactivated."
      />
      <Card>
        <Tabs tabs={TABS} active={tab} onChange={setTab} />
        <CardContent className="pt-4">
          {/* Keyed so each level keeps no filter from another. */}
          <OrgUnitsCard key={tab} level={tab} />
        </CardContent>
      </Card>
    </>
  );
}

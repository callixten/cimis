'use client';

import { PageHeader } from '@/components/layout/PageHeader';
import { Card, CardContent, CardHeader, CardTitle, ErrorState, SkeletonCards } from '@/components/ui';
import { useSchoolProfile } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import type { SchoolLeader } from '@/types/school';
import { LogoCard } from './LogoCard';
import { ProfileForm } from './ProfileForm';

export default function SchoolProfilePage() {
  const profile = useSchoolProfile();
  return (
    <div className="space-y-4">
      <PageHeader
        title="School profile"
        description="How your school appears across CIMIS. The code and location are kept by the administrator who created the school."
      />
      {profile.isLoading ? (
        <SkeletonCards />
      ) : profile.isError ? (
        <ErrorState message={errorMessage(profile.error, 'Could not load the profile')} onRetry={() => void profile.refetch()} />
      ) : profile.data ? (
        <div className="grid gap-4 lg:grid-cols-[1fr_18rem]">
          {/* Keyed on the saved values so the form restarts from them after a save elsewhere. */}
          <ProfileForm key={profile.data.name + profile.data.motto} profile={profile.data} />
          <div className="space-y-4">
            <LogoCard hasLogo={profile.data.hasLogo} />
            <LeadersCard leaders={profile.data.leaders} />
          </div>
        </div>
      ) : null}
    </div>
  );
}

/** Head Teacher and DOS, from the accounts: change them on the Teachers screen. */
function LeadersCard({ leaders }: { leaders: SchoolLeader[] }) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Leadership</CardTitle>
      </CardHeader>
      <CardContent className="space-y-3">
        {leaders.length === 0 ? (
          <p className="text-sm text-slate-500">No Head Teacher or DOS account yet.</p>
        ) : (
          leaders.map((l) => (
            <div key={l.id}>
              <p className="text-xs uppercase tracking-wide text-slate-500">{l.positionLabel}</p>
              <p className="font-medium text-slate-900">{l.fullName}</p>
              {l.phone || l.email ? (
                <p className="text-xs text-slate-500">{[l.phone, l.email].filter(Boolean).join(' · ')}</p>
              ) : null}
            </div>
          ))
        )}
        <p className="text-xs text-slate-400">Add a DOS on the Teachers screen.</p>
      </CardContent>
    </Card>
  );
}

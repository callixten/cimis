'use client';

import { PageHeader } from '@/components/layout/PageHeader';
import { ErrorState, SkeletonCards } from '@/components/ui';
import { useSettings } from '@/hooks/rq/useAdminSystem';
import { errorMessage } from '@/lib/api/client';
import { RuntimeCard } from './RuntimeCard';
import { SettingsCard } from './SettingsCard';

export default function AdminSettingsPage() {
  const settings = useSettings();
  return (
    <div className="space-y-4">
      <PageHeader title="Configuration" description="Settings that change how progress is forecast, and the runtime facts." />
      {settings.isLoading ? (
        <SkeletonCards />
      ) : settings.isError ? (
        <ErrorState message={errorMessage(settings.error, 'Could not load the settings')} onRetry={() => void settings.refetch()} />
      ) : settings.data ? (
        <>
          <SettingsCard settings={settings.data.settings} />
          <RuntimeCard runtime={settings.data.runtime} />
        </>
      ) : null}
    </div>
  );
}

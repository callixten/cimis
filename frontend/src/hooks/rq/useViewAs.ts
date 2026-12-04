import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useRouter } from 'next/navigation';

import { useAuth } from '@/context/AuthContext';
import { viewAsApi } from '@/lib/api/admin';
import type { OrgLevel } from '@/types';

/**
 * Switching level changes what every query returns, so the whole cache is dropped (as on sign
 * out), the user is re-read for the new menu, and the dashboard of the new level is shown.
 */
function useAfterSwitch() {
  const queryClient = useQueryClient();
  const { refreshUser } = useAuth();
  const router = useRouter();
  return async () => {
    queryClient.clear();
    await refreshUser();
    router.push('/dashboard');
  };
}

export function useStartViewAs() {
  const after = useAfterSwitch();
  return useMutation({
    mutationFn: ({ level, orgId }: { level: OrgLevel; orgId: string | null }) => viewAsApi.start(level, orgId),
    onSuccess: after,
  });
}

export function useEndViewAs() {
  const after = useAfterSwitch();
  return useMutation({ mutationFn: viewAsApi.end, onSuccess: after });
}

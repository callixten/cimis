import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { adminSystemApi } from '@/lib/api/admin';
import type { AuditFilters } from '@/types/admin';
import { queryKeys } from './keys';

export function useSettings() {
  return useQuery({ queryKey: queryKeys.admin.settings, queryFn: adminSystemApi.settings });
}

export function useSystemStatus() {
  return useQuery({ queryKey: queryKeys.admin.status, queryFn: adminSystemApi.status, refetchInterval: 60_000 });
}

export function useAuditLog(filters: AuditFilters, page: number) {
  return useQuery({
    queryKey: queryKeys.admin.audit(filters, page),
    queryFn: () => adminSystemApi.audit(filters, page),
    placeholderData: keepPreviousData,
  });
}

/** The forecast knobs move every status figure, so the teacher area is refreshed too. */
export function useUpdateSetting() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ key, value }: { key: string; value: string }) => adminSystemApi.updateSetting(key, value),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.admin.settings });
      void queryClient.invalidateQueries({ queryKey: queryKeys.teacher.all });
      void queryClient.invalidateQueries({ queryKey: queryKeys.records.all });
      void queryClient.invalidateQueries({ queryKey: queryKeys.notifications.all });
    },
  });
}

export function useClearCaches() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: adminSystemApi.clearCaches,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: queryKeys.admin.all }),
  });
}

export function useRevokeSessions() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: adminSystemApi.revokeSessions,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: queryKeys.admin.all }),
  });
}

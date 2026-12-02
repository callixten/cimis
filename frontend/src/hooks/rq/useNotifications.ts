import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { notificationsApi } from '@/lib/api/notifications';
import { queryKeys } from './keys';

export function useNotifications(page: number) {
  return useQuery({ queryKey: queryKeys.notifications.list(page), queryFn: () => notificationsApi.list(page) });
}

export function useUnreadCount(enabled = true) {
  return useQuery({
    queryKey: queryKeys.notifications.unread,
    queryFn: notificationsApi.unreadCount,
    enabled,
    // A badge in the chrome: refresh occasionally so a rejection shows up without a reload.
    refetchInterval: 60_000,
  });
}

export function useMarkRead() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => notificationsApi.markRead(id),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.notifications.all });
      void queryClient.invalidateQueries({ queryKey: queryKeys.teacher.dashboard });
    },
  });
}

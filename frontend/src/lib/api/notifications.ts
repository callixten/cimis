import client from './client';
import type { Notification, Page } from '@/types';

export const notificationsApi = {
  list: (page: number) =>
    client.get<Page<Notification>>('/notifications', { params: { page, size: 20 } }).then((r) => r.data),
  unreadCount: () => client.get<{ count: number }>('/notifications/unread-count').then((r) => r.data.count),
  markRead: (id: string) => client.post<void>(`/notifications/${id}/read`).then(() => undefined),
};

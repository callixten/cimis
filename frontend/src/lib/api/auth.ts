import client from './client';
import type { AuthUser } from '@/types';

export const authApi = {
  login: (username: string, password: string) =>
    client.post<AuthUser>('/auth/login', { username, password }).then((r) => r.data),
  logout: () => client.post<void>('/auth/logout').then(() => undefined),
  me: () => client.get<AuthUser>('/auth/me').then((r) => r.data),
  changePassword: (currentPassword: string, newPassword: string) =>
    client.post<AuthUser>('/auth/change-password', { currentPassword, newPassword }).then((r) => r.data),
};

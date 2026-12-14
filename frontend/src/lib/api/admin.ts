import client from './client';
import type { OrgLevel, Page, ViewAs } from '@/types';
import type {
  AdminUser,
  BulkResetBody,
  AuditFilters,
  AuditRecord,
  CreateUserBody,
  OrgOption,
  OrgUnit,
  OrgUnitBody,
  OrgUnitFilters,
  OrgUnitKind,
  RoleInfo,
  Setting,
  Settings,
  SystemStatus,
  UnitLevel,
  UserBody,
  UserFilters,
} from '@/types/admin';

/** Drops empty filters so the URL carries only what narrows the list. */
function params<T extends object>(filters: T, page: number, size: number) {
  const entries = Object.entries(filters).filter(([, v]) => v !== undefined && v !== null && v !== '');
  return { ...Object.fromEntries(entries), page, size };
}

export const adminUsersApi = {
  list: (filters: UserFilters, page: number) =>
    client.get<Page<AdminUser>>('/admin/users', { params: params(filters, page, 20) }).then((r) => r.data),
  create: (body: CreateUserBody) => client.post<AdminUser>('/admin/users', body).then((r) => r.data),
  update: (id: string, body: UserBody) => client.put<AdminUser>(`/admin/users/${id}`, body).then((r) => r.data),
  /** mustChange false lets the owner keep using the password. */
  resetPassword: (id: string, temporaryPassword: string, mustChange: boolean) =>
    client.post<AdminUser>(`/admin/users/${id}/reset-password`, { temporaryPassword, mustChange }).then((r) => r.data),
  /** One password for every active account of a level, optionally within a district. */
  resetPasswords: (body: BulkResetBody) =>
    client.post<{ reset: number }>('/admin/users/reset-password', body).then((r) => r.data),
  setActive: (id: string, active: boolean) =>
    client.post<AdminUser>(`/admin/users/${id}/${active ? 'activate' : 'deactivate'}`).then((r) => r.data),
  unlock: (id: string) => client.post<AdminUser>(`/admin/users/${id}/unlock`).then((r) => r.data),
  roles: () => client.get<RoleInfo[]>('/admin/roles').then((r) => r.data),
};

export const adminOrgApi = {
  list: (level: OrgUnitKind, filters: OrgUnitFilters, page: number) =>
    client.get<Page<OrgUnit>>(`/admin/org/${level}`, { params: params(filters, page, 20) }).then((r) => r.data),
  lookup: (level: OrgUnitKind, parentId?: string) =>
    client.get<OrgOption[]>(`/admin/org/${level}/lookup`, { params: { parentId } }).then((r) => r.data),
  create: (level: UnitLevel, body: OrgUnitBody) =>
    client.post<OrgUnit>(`/admin/org/${level}`, body).then((r) => r.data),
  update: (level: UnitLevel, id: string, body: OrgUnitBody) =>
    client.put<OrgUnit>(`/admin/org/${level}/${id}`, body).then((r) => r.data),
  setActive: (level: UnitLevel, id: string, active: boolean) =>
    client.post<OrgUnit>(`/admin/org/${level}/${id}/${active ? 'activate' : 'deactivate'}`).then((r) => r.data),
};

export const adminSystemApi = {
  settings: () => client.get<Settings>('/admin/settings').then((r) => r.data),
  updateSetting: (key: string, value: string) =>
    client.put<Setting>(`/admin/settings/${key}`, { value }).then((r) => r.data),
  status: () => client.get<SystemStatus>('/admin/system/status').then((r) => r.data),
  clearCaches: () => client.post<void>('/admin/system/caches/clear').then(() => undefined),
  revokeSessions: () =>
    client.post<{ revoked: number }>('/admin/system/sessions/revoke-all').then((r) => r.data),
  audit: (filters: AuditFilters, page: number) =>
    client.get<Page<AuditRecord>>('/admin/audit', { params: params(filters, page, 25) }).then((r) => r.data),
};

export const viewAsApi = {
  start: (level: OrgLevel, orgId: string | null) =>
    client.post<ViewAs>('/admin/view-as', { level, orgId }).then((r) => r.data),
  end: () => client.delete<void>('/admin/view-as').then(() => undefined),
};

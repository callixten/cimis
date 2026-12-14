import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { adminUsersApi } from '@/lib/api/admin';
import type { BulkResetBody, CreateUserBody, UserBody, UserFilters } from '@/types/admin';
import { queryKeys } from './keys';

export function useAdminUsers(filters: UserFilters, page: number) {
  return useQuery({
    queryKey: queryKeys.admin.users(filters, page),
    queryFn: () => adminUsersApi.list(filters, page),
    placeholderData: keepPreviousData,
  });
}

export function useRoles() {
  return useQuery({ queryKey: queryKeys.admin.roles, queryFn: adminUsersApi.roles });
}

/** An account change can move role counts and the overview figures too. */
function useInvalidateUsers() {
  const queryClient = useQueryClient();
  return () => {
    void queryClient.invalidateQueries({ queryKey: queryKeys.admin.usersAll });
    void queryClient.invalidateQueries({ queryKey: queryKeys.admin.roles });
    void queryClient.invalidateQueries({ queryKey: queryKeys.admin.status });
  };
}

export function useSaveUser() {
  const invalidate = useInvalidateUsers();
  return useMutation({
    mutationFn: ({ id, body }: { id?: string; body: CreateUserBody | UserBody }) =>
      id ? adminUsersApi.update(id, body) : adminUsersApi.create(body as CreateUserBody),
    onSuccess: invalidate,
  });
}

export function useResetPassword() {
  const invalidate = useInvalidateUsers();
  return useMutation({
    mutationFn: ({ id, temporaryPassword, mustChange }: { id: string; temporaryPassword: string; mustChange: boolean }) =>
      adminUsersApi.resetPassword(id, temporaryPassword, mustChange),
    onSuccess: invalidate,
  });
}

export function useResetPasswords() {
  const invalidate = useInvalidateUsers();
  return useMutation({ mutationFn: (body: BulkResetBody) => adminUsersApi.resetPasswords(body), onSuccess: invalidate });
}

export function useSetUserActive() {
  const invalidate = useInvalidateUsers();
  return useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) => adminUsersApi.setActive(id, active),
    onSuccess: invalidate,
  });
}

export function useUnlockUser() {
  const invalidate = useInvalidateUsers();
  return useMutation({ mutationFn: (id: string) => adminUsersApi.unlock(id), onSuccess: invalidate });
}

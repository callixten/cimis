'use client';

import { toast } from 'sonner';

import { ActiveToggle } from '@/components/admin/ActiveToggle';
import { Badge, Button, TableWrapper, Td, Th, Tr } from '@/components/ui';
import { useSetUserActive, useUnlockUser } from '@/hooks/rq/useAdminUsers';
import { errorMessage } from '@/lib/api/client';
import type { AdminUser } from '@/types/admin';

function scopeOf(u: AdminUser): string {
  return [u.schoolName, u.sectorName, u.districtName].filter(Boolean).join(' · ') || 'National';
}

export function UsersTable({
  users,
  onEdit,
  onResetPassword,
}: {
  users: AdminUser[];
  onEdit: (user: AdminUser) => void;
  onResetPassword: (user: AdminUser) => void;
}) {
  const setActive = useSetUserActive();
  const unlock = useUnlockUser();

  const doUnlock = async (u: AdminUser) => {
    try {
      await unlock.mutateAsync(u.id);
      toast.success(`${u.fullName} can sign in again`);
    } catch (e) {
      toast.error(errorMessage(e, 'Could not unlock the account'));
    }
  };

  return (
    <TableWrapper>
      <thead>
        <tr>
          <Th>Name</Th>
          <Th>Role</Th>
          <Th>Scope</Th>
          <Th>Status</Th>
          <Th className="text-right">Actions</Th>
        </tr>
      </thead>
      <tbody>
        {users.map((u) => (
          <Tr key={u.id}>
            <Td>
              <p className="font-medium text-slate-900">{u.fullName}</p>
              <p className="text-xs text-slate-500">
                {u.username}
                {u.email ? ` · ${u.email}` : ''}
              </p>
            </Td>
            <Td className="whitespace-nowrap">{u.roleLabel}</Td>
            <Td>{scopeOf(u)}</Td>
            <Td>
              <div className="flex flex-wrap gap-1">
                <Badge tone={u.active ? 'success' : 'neutral'}>{u.active ? 'Active' : 'Inactive'}</Badge>
                {u.locked ? <Badge tone="danger">Locked</Badge> : null}
                {u.mustChangePassword ? <Badge tone="warning">Temporary password</Badge> : null}
              </div>
            </Td>
            <Td>
              <div className="flex flex-wrap justify-end gap-1">
                <Button size="sm" variant="outline" onClick={() => onEdit(u)}>
                  Edit
                </Button>
                <Button size="sm" variant="ghost" onClick={() => onResetPassword(u)}>
                  Reset password
                </Button>
                {u.locked ? (
                  <Button size="sm" variant="ghost" onClick={() => void doUnlock(u)} loading={unlock.isPending}>
                    Unlock
                  </Button>
                ) : null}
                <ActiveToggle
                  active={u.active}
                  name={u.fullName}
                  consequence={`${u.fullName} will be signed out and unable to sign in.`}
                  pending={setActive.isPending}
                  onToggle={(active) => setActive.mutateAsync({ id: u.id, active })}
                />
              </div>
            </Td>
          </Tr>
        ))}
      </tbody>
    </TableWrapper>
  );
}

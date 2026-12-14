'use client';

import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useResetPasswords, useRoles } from '@/hooks/rq/useAdminUsers';
import { useOrgLookup } from '@/hooks/rq/useAdminOrg';
import type { Role } from '@/types';
import { AFTER_SIGN_IN, TEMPORARY_PASSWORD, mustChange } from './passwordFields';

const NATIONWIDE = '__all';

/**
 * One temporary password for every active account of a level (role), across the country or in
 * one district. System Administrators are left out, and so is the administrator doing it.
 */
export function BulkResetDialog({ open, onOpenChange }: { open: boolean; onOpenChange: (open: boolean) => void }) {
  const roles = useRoles();
  const districts = useOrgLookup('DISTRICT');
  const reset = useResetPasswords();

  const fields: FieldSpec[] = [
    {
      name: 'role',
      label: 'Level',
      kind: 'select',
      required: true,
      options: (roles.data ?? [])
        .filter((r) => r.role !== 'SYSTEM_ADMIN')
        .map((r) => ({ value: r.role, label: r.label, hint: `${r.activeUsers} active account(s)` })),
    },
    {
      name: 'districtId',
      label: 'Where',
      kind: 'select',
      required: true,
      options: [
        { value: NATIONWIDE, label: 'Everywhere' },
        ...(districts.data ?? []).map((d) => ({ value: d.id, label: `${d.name} district` })),
      ],
    },
    { ...TEMPORARY_PASSWORD, hint: 'Every account of this level gets this same password. Share it in confidence.' },
    AFTER_SIGN_IN,
  ];

  return (
    <FormDialog
      open={open}
      onOpenChange={onOpenChange}
      title="Reset the passwords of a level"
      description="Every active account of the chosen level gets the same password, and all their sessions end at once. System Administrators are reset one at a time."
      fields={fields}
      initial={{ districtId: NATIONWIDE, afterSignIn: 'MUST_CHANGE' }}
      submitLabel="Reset all their passwords"
      success={(result) => `Reset ${(result as { reset: number }).reset} password(s)`}
      onSubmit={(body) =>
        reset.mutateAsync({
          role: body.role as Role,
          districtId: body.districtId === NATIONWIDE ? null : String(body.districtId),
          temporaryPassword: String(body.temporaryPassword),
          mustChange: mustChange(body.afterSignIn),
        })
      }
    />
  );
}

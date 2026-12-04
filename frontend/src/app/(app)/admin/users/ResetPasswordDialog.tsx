'use client';

import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useResetPassword } from '@/hooks/rq/useAdminUsers';
import type { AdminUser } from '@/types/admin';

const FIELDS: FieldSpec[] = [
  {
    name: 'temporaryPassword',
    label: 'Temporary password',
    kind: 'password',
    required: true,
    min: 8,
    maxLength: 128,
    hint: 'Give it to the person in confidence. They must replace it when they next sign in.',
  },
];

export function ResetPasswordDialog({ user, onClose }: { user: AdminUser | null; onClose: () => void }) {
  const reset = useResetPassword();
  return (
    <FormDialog
      open={user !== null}
      onOpenChange={(open) => !open && onClose()}
      title={`Reset the password of ${user?.fullName ?? ''}`}
      description="Their current sessions end at once."
      fields={FIELDS}
      submitLabel="Reset password"
      success="Password reset"
      onSubmit={(body) => reset.mutateAsync({ id: user!.id, temporaryPassword: String(body.temporaryPassword) })}
    />
  );
}

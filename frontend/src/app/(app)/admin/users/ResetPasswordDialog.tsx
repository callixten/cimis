'use client';

import { FormDialog } from '@/components/admin/FormDialog';
import { useResetPassword } from '@/hooks/rq/useAdminUsers';
import type { AdminUser } from '@/types/admin';
import { AFTER_SIGN_IN, TEMPORARY_PASSWORD, mustChange } from './passwordFields';

/** Resets one account's password; the administrator decides whether it must be replaced. */
export function ResetPasswordDialog({ user, onClose }: { user: AdminUser | null; onClose: () => void }) {
  const reset = useResetPassword();
  return (
    <FormDialog
      open={user !== null}
      onOpenChange={(open) => !open && onClose()}
      title={`Reset the password of ${user?.fullName ?? ''}`}
      description="Their current sessions end at once."
      fields={[TEMPORARY_PASSWORD, AFTER_SIGN_IN]}
      initial={{ afterSignIn: 'MUST_CHANGE' }}
      submitLabel="Reset password"
      success="Password reset"
      onSubmit={(body) =>
        reset.mutateAsync({
          id: user!.id,
          temporaryPassword: String(body.temporaryPassword),
          mustChange: mustChange(body.afterSignIn),
        })
      }
    />
  );
}

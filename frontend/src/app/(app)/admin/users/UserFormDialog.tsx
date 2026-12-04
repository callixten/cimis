'use client';

import { useState } from 'react';
import { useForm, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

import { EMPTY_PATH, OrgCascade, chosenUnit, type OrgPath } from '@/components/admin/OrgCascade';
import {
  Button,
  Dialog,
  DialogClose,
  DialogContent,
  DialogFooter,
  FieldError,
  Input,
  Label,
  PasswordInput,
  SelectField,
} from '@/components/ui';
import { useRoles, useSaveUser } from '@/hooks/rq/useAdminUsers';
import { errorMessage } from '@/lib/api/client';
import type { Role } from '@/types';
import type { AdminUser } from '@/types/admin';

const schema = z.object({
  username: z.string().trim(),
  temporaryPassword: z.string(),
  fullName: z.string().trim().min(1, 'Enter the full name').max(150),
  email: z.union([z.literal(''), z.email('Enter a valid email address')]),
  phone: z.string().trim().max(20, 'Use at most 20 characters'),
  role: z.string().min(1, 'Choose a role'),
});
type Values = z.infer<typeof schema>;

/** `user` null creates an account; otherwise edits it. The role decides which unit is asked for. */
export function UserFormDialog({
  open,
  user,
  onOpenChange,
}: {
  open: boolean;
  user: AdminUser | null;
  onOpenChange: (open: boolean) => void;
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent
        title={user ? `Edit ${user.fullName}` : 'New account'}
        description={
          user
            ? 'A change of role or scope signs the person out, so their next session carries it.'
            : 'The person signs in with the temporary password and must replace it at once.'
        }
      >
        {open ? <UserForm user={user} onDone={() => onOpenChange(false)} /> : null}
      </DialogContent>
    </Dialog>
  );
}

function UserForm({ user, onDone }: { user: AdminUser | null; onDone: () => void }) {
  const roles = useRoles();
  const save = useSaveUser();
  const [failure, setFailure] = useState<string | null>(null);
  const [path, setPath] = useState<OrgPath>(
    user
      ? { provinceId: '', districtId: user.districtId ?? '', sectorId: user.sectorId ?? '', schoolId: user.schoolId ?? '' }
      : EMPTY_PATH,
  );
  const [scopeError, setScopeError] = useState<string | null>(null);

  const {
    register,
    control,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: {
      username: user?.username ?? '',
      temporaryPassword: '',
      fullName: user?.fullName ?? '',
      email: user?.email ?? '',
      phone: user?.phone ?? '',
      role: user?.role ?? '',
    },
  });
  const role = useWatch({ control, name: 'role' }) as Role | '';
  const scopeLevel = roles.data?.find((r) => r.role === role)?.scopeLevel ?? 'NATIONAL';

  const submit = async (v: Values) => {
    setFailure(null);
    setScopeError(null);
    if (!user) {
      if (!/^[a-zA-Z0-9._-]{3,64}$/.test(v.username)) {
        setError('username', { message: 'Use 3 to 64 letters, digits, dots, dashes or underscores' });
        return;
      }
      if (v.temporaryPassword.length < 8) {
        setError('temporaryPassword', { message: 'Use at least 8 characters' });
        return;
      }
    }
    const unit = scopeLevel === 'NATIONAL' ? '' : chosenUnit(scopeLevel, path);
    if (scopeLevel !== 'NATIONAL' && !unit) {
      setScopeError(`Choose the ${scopeLevel.toLowerCase()} this person works in`);
      return;
    }
    const body = {
      fullName: v.fullName,
      email: v.email || null,
      phone: v.phone || null,
      role: v.role as Role,
      // The backend keeps only the id the role needs and fills its parents itself.
      districtId: scopeLevel === 'DISTRICT' ? unit : null,
      sectorId: scopeLevel === 'SECTOR' ? unit : null,
      schoolId: scopeLevel === 'SCHOOL' ? unit : null,
    };
    try {
      await save.mutateAsync(
        user ? { id: user.id, body } : { body: { ...body, username: v.username, temporaryPassword: v.temporaryPassword } },
      );
      toast.success(user ? 'Account updated' : 'Account created');
      onDone();
    } catch (e) {
      setFailure(errorMessage(e, 'Could not save the account'));
    }
  };

  return (
    <form onSubmit={handleSubmit(submit)} noValidate className="space-y-4">
      {!user ? (
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <Label htmlFor="u-username">Username</Label>
            <Input id="u-username" autoCapitalize="none" {...register('username')} />
            <FieldError>{errors.username?.message}</FieldError>
          </div>
          <div>
            <Label htmlFor="u-password">Temporary password</Label>
            <PasswordInput id="u-password" autoComplete="new-password" {...register('temporaryPassword')} />
            <FieldError>{errors.temporaryPassword?.message}</FieldError>
          </div>
        </div>
      ) : null}
      <div>
        <Label htmlFor="u-name">Full name</Label>
        <Input id="u-name" {...register('fullName')} />
        <FieldError>{errors.fullName?.message}</FieldError>
      </div>
      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <Label htmlFor="u-email">Email (optional)</Label>
          <Input id="u-email" type="email" {...register('email')} />
          <FieldError>{errors.email?.message}</FieldError>
        </div>
        <div>
          <Label htmlFor="u-phone">Phone (optional)</Label>
          <Input id="u-phone" type="tel" {...register('phone')} />
          <FieldError>{errors.phone?.message}</FieldError>
        </div>
      </div>
      <div>
        <Label htmlFor="u-role">Role</Label>
        <SelectField
          control={control}
          name="role"
          id="u-role"
          placeholder="Choose a role"
          options={(roles.data ?? []).map((r) => ({ value: r.role, label: r.label, hint: r.responsibilities }))}
        />
        <FieldError>{errors.role?.message}</FieldError>
      </div>
      {role && scopeLevel !== 'NATIONAL' ? (
        <div>
          <OrgCascade depth={scopeLevel} value={path} onChange={setPath} idPrefix="u-scope" />
          <FieldError>{scopeError ?? undefined}</FieldError>
        </div>
      ) : null}

      {failure ? (
        <p className="rounded-md bg-red-50 p-3 text-sm text-red-700" role="alert">
          {failure}
        </p>
      ) : null}

      <DialogFooter>
        <DialogClose asChild>
          <Button type="button" variant="outline">
            Cancel
          </Button>
        </DialogClose>
        <Button type="submit" loading={isSubmitting}>
          {user ? 'Save changes' : 'Create account'}
        </Button>
      </DialogFooter>
    </form>
  );
}

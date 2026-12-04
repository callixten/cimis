'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

import { CimisLogo } from '@/components/brand/CimisLogo';
import { Button, FieldError, Label, PasswordInput, Spinner } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { errorMessage } from '@/lib/api/client';

const schema = z
  .object({
    currentPassword: z.string().min(1, 'Enter the password you signed in with'),
    newPassword: z.string().min(8, 'Use at least 8 characters').max(128, 'Use at most 128 characters'),
    confirm: z.string(),
  })
  .refine((v) => v.newPassword === v.confirm, { path: ['confirm'], message: 'The two passwords differ' })
  .refine((v) => v.newPassword !== v.currentPassword, {
    path: ['newPassword'],
    message: 'Choose a password different from the temporary one',
  });

type FormValues = z.infer<typeof schema>;

/**
 * An account created or reset by a System Administrator starts with a temporary password, and the
 * backend refuses every other request until it is changed. Signed-in users can also come here.
 */
export default function ChangePasswordPage() {
  const router = useRouter();
  const { user, loading, mustChangePassword, changePassword, signOut } = useAuth();
  const [failure, setFailure] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  useEffect(() => {
    if (!loading && !user) router.replace('/login');
  }, [loading, user, router]);

  if (loading || !user) {
    return (
      <div className="flex min-h-dvh items-center justify-center">
        <Spinner label="Loading…" />
      </div>
    );
  }

  const onSubmit = async (values: FormValues) => {
    setFailure(null);
    try {
      await changePassword(values.currentPassword, values.newPassword);
      toast.success('Password changed');
      router.replace('/dashboard');
    } catch (error) {
      setFailure(errorMessage(error, 'Could not change the password'));
    }
  };

  return (
    <main className="flex min-h-dvh items-center justify-center px-4 py-10">
      <div className="w-full max-w-md">
        <CimisLogo tagline className="mb-8" />
        <h1 className="text-2xl font-bold text-slate-900">Choose a new password</h1>
        <p className="mt-1 text-sm text-slate-500">
          {mustChangePassword
            ? `Welcome, ${user.fullName}. Your account has a temporary password; replace it to continue.`
            : 'Enter your current password, then the new one twice.'}
        </p>

        <form onSubmit={handleSubmit(onSubmit)} noValidate className="mt-6 space-y-4">
          <div>
            <Label htmlFor="currentPassword">{mustChangePassword ? 'Temporary password' : 'Current password'}</Label>
            <PasswordInput id="currentPassword" autoComplete="current-password" {...register('currentPassword')} />
            <FieldError>{errors.currentPassword?.message}</FieldError>
          </div>
          <div>
            <Label htmlFor="newPassword">New password</Label>
            <PasswordInput id="newPassword" autoComplete="new-password" {...register('newPassword')} />
            <FieldError>{errors.newPassword?.message}</FieldError>
          </div>
          <div>
            <Label htmlFor="confirm">Repeat the new password</Label>
            <PasswordInput id="confirm" autoComplete="new-password" {...register('confirm')} />
            <FieldError>{errors.confirm?.message}</FieldError>
          </div>

          {failure ? (
            <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700" role="alert">
              {failure}
            </p>
          ) : null}

          <Button type="submit" className="w-full" loading={isSubmitting}>
            Change password
          </Button>
          <Button type="button" variant="ghost" className="w-full" onClick={() => void signOut()}>
            Sign out
          </Button>
        </form>
      </div>
    </main>
  );
}

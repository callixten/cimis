'use client';

import { Suspense, useEffect, useState } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

import { CimisLogo } from '@/components/brand/CimisLogo';
import { Button, FieldError, Input, Label, PasswordInput } from '@/components/ui';
import { useAuth } from '@/context/AuthContext';
import { errorMessage } from '@/lib/api/client';
import { BrandPanel } from './BrandPanel';

const schema = z.object({
  username: z.string().min(1, 'Username is required'),
  password: z.string().min(1, 'Password is required'),
});

type FormValues = z.infer<typeof schema>;

function LoginForm() {
  const router = useRouter();
  const params = useSearchParams();
  const { signIn, user, loading } = useAuth();
  const [failure, setFailure] = useState<string | null>(null);

  const next = params.get('next') ?? '/dashboard';
  const reason = params.get('reason');

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  useEffect(() => {
    if (!loading && user) router.replace(next);
  }, [loading, user, next, router]);

  const onSubmit = async (values: FormValues) => {
    setFailure(null);
    try {
      await signIn(values.username, values.password);
      router.replace(next);
    } catch (error) {
      // The backend answers a wrong password and an unknown username identically.
      setFailure(errorMessage(error, 'Could not sign in'));
    }
  };

  return (
    <main className="grid min-h-dvh lg:grid-cols-[1.2fr_1fr]">
      <BrandPanel />

      <section className="flex flex-col justify-center px-4 py-10 sm:px-10">
        <div className="mx-auto w-full max-w-md">
          <CimisLogo tagline className="mb-10" />

          <h1 className="text-3xl font-extrabold tracking-tight text-slate-900 sm:text-4xl">
            Sign in to <span className="text-brand">CIMIS</span>
          </h1>
          <p className="mt-2 text-base text-slate-500">Use your CIMIS account to continue</p>

          {reason === 'expired' ? (
            <p className="mt-6 rounded-lg bg-amber-50 p-3 text-sm text-amber-800">
              Your session has ended. Please sign in again.
            </p>
          ) : null}

          <form onSubmit={handleSubmit(onSubmit)} noValidate className="mt-8">
            <div className="mb-5">
              <Label htmlFor="username" className="font-semibold text-slate-900">
                Username
              </Label>
              <Input
                id="username"
                autoComplete="username"
                autoCapitalize="none"
                autoFocus
                placeholder="Enter your username"
                className="h-12 rounded-xl bg-white text-base"
                {...register('username')}
              />
              <FieldError>{errors.username?.message}</FieldError>
            </div>

            <div className="mb-6">
              <Label htmlFor="password" className="font-semibold text-slate-900">
                Password
              </Label>
              <PasswordInput
                id="password"
                autoComplete="current-password"
                placeholder="Enter your password"
                {...register('password')}
              />
              <FieldError>{errors.password?.message}</FieldError>
            </div>

            {failure ? (
              <p className="mb-4 rounded-lg bg-red-50 p-3 text-sm text-red-700" role="alert">
                {failure}
              </p>
            ) : null}

            <Button type="submit" className="w-full rounded-xl" size="lg" loading={isSubmitting}>
              Continue
            </Button>
          </form>

          <p className="mt-10 text-center text-xs text-slate-400">
            No account yet? Ask your school&rsquo;s head teacher or district office.
          </p>
        </div>
      </section>
    </main>
  );
}

export default function LoginPage() {
  // useSearchParams needs a Suspense boundary during prerender.
  return (
    <Suspense fallback={null}>
      <LoginForm />
    </Suspense>
  );
}

'use client';

import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

import { Button, Card, CardContent, CardHeader, CardTitle, FieldError, Input, Label, SelectField } from '@/components/ui';
import { useSaveSchoolProfile, useSchoolLookups } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import type { Ownership, SchoolProfile } from '@/types/school';

const OWNERSHIP: { value: Ownership; label: string }[] = [
  { value: 'PUBLIC', label: 'Public' },
  { value: 'GOVERNMENT_AIDED', label: 'Government-aided' },
  { value: 'PRIVATE', label: 'Private' },
];

const schema = z.object({
  name: z.string().trim().min(1, 'Enter the school name').max(150, 'Use at most 150 characters'),
  phone: z.string().trim().max(20, 'Use at most 20 characters'),
  email: z.union([z.literal(''), z.email('Enter a valid email address')]),
  poBox: z.string().trim().max(40, 'Use at most 40 characters'),
  motto: z.string().trim().max(200, 'Use at most 200 characters'),
  ownership: z.string(),
  levelIds: z.array(z.string()),
});
type Values = z.infer<typeof schema>;

/** The part of the profile the Head Teacher keeps. Code and address are shown, not edited. */
export function ProfileForm({ profile }: { profile: SchoolProfile }) {
  const save = useSaveSchoolProfile();
  const [failure, setFailure] = useState<string | null>(null);
  const {
    register,
    control,
    watch,
    setValue,
    handleSubmit,
    formState: { errors, isSubmitting, isDirty },
    reset,
  } = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: profile.name,
      phone: profile.phone ?? '',
      email: profile.email ?? '',
      poBox: profile.poBox ?? '',
      motto: profile.motto ?? '',
      ownership: profile.ownership ?? '',
      levelIds: profile.levelIds,
    },
  });

  const submit = async (v: Values) => {
    setFailure(null);
    try {
      const saved = await save.mutateAsync({
        ...v,
        phone: v.phone || null,
        email: v.email || null,
        poBox: v.poBox || null,
        motto: v.motto || null,
        ownership: (v.ownership || null) as Ownership | null,
      });
      reset(v);
      toast.success(`${saved.name} saved`);
    } catch (e) {
      setFailure(errorMessage(e, 'Could not save the profile'));
    }
  };

  // Ticks of the levels the administrators keep; the school's own choice is levelIds.
  const levels = useSchoolLookups().data?.levels ?? [];
  const chosen = watch('levelIds');
  const tick = (id: string, on: boolean) =>
    setValue('levelIds', on ? [...chosen, id] : chosen.filter((x) => x !== id), { shouldDirty: true });

  const address = [profile.sectorName, profile.districtName, profile.provinceName].filter(Boolean).join(', ');

  return (
    <Card>
      <CardHeader>
        <CardTitle>School details</CardTitle>
        <p className="text-sm text-slate-500">
          Code <span className="font-mono">{profile.code}</span> · {address || 'No address'} — set by the administrator.
        </p>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit(submit)} noValidate className="space-y-4">
          <div>
            <Label htmlFor="sp-name">School name</Label>
            <Input id="sp-name" {...register('name')} />
            <FieldError>{errors.name?.message}</FieldError>
          </div>
          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <Label htmlFor="sp-phone">Phone (optional)</Label>
              <Input id="sp-phone" type="tel" {...register('phone')} />
              <FieldError>{errors.phone?.message}</FieldError>
            </div>
            <div>
              <Label htmlFor="sp-email">Email (optional)</Label>
              <Input id="sp-email" type="email" {...register('email')} />
              <FieldError>{errors.email?.message}</FieldError>
            </div>
            <div>
              <Label htmlFor="sp-pobox">P.O. Box (optional)</Label>
              <Input id="sp-pobox" {...register('poBox')} />
              <FieldError>{errors.poBox?.message}</FieldError>
            </div>
          </div>
          <div className="grid gap-4 sm:grid-cols-[14rem_1fr]">
            <div>
              <Label htmlFor="sp-ownership">Ownership</Label>
              <SelectField control={control} name="ownership" id="sp-ownership" options={OWNERSHIP} placeholder="Choose" />
            </div>
            <div>
              <Label htmlFor="sp-motto">Motto (optional)</Label>
              <Input id="sp-motto" {...register('motto')} />
              <FieldError>{errors.motto?.message}</FieldError>
            </div>
          </div>
          <fieldset>
            <legend className="mb-2 text-sm font-medium text-slate-700">Levels offered</legend>
            <div className="flex flex-wrap gap-x-5 gap-y-2">
              {levels.map((l) => (
                <label key={l.id} className="flex items-center gap-2 text-sm text-slate-700">
                  <input
                    type="checkbox"
                    className="h-4 w-4 accent-brand"
                    checked={chosen.includes(l.id)}
                    onChange={(e) => tick(l.id, e.target.checked)}
                  />
                  {l.name}
                </label>
              ))}
            </div>
          </fieldset>

          {failure ? (
            <p className="rounded-md bg-red-50 p-3 text-sm text-red-700" role="alert">
              {failure}
            </p>
          ) : null}
          <div className="flex justify-end">
            <Button type="submit" loading={isSubmitting} disabled={!isDirty}>
              Save details
            </Button>
          </div>
        </form>
      </CardContent>
    </Card>
  );
}

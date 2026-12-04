'use client';

import { useMemo, useState } from 'react';
import { useForm, type Resolver } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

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
  Textarea,
  type SelectOption,
} from '@/components/ui';
import { errorMessage } from '@/lib/api/client';

export interface FieldSpec {
  name: string;
  label: string;
  kind?: 'text' | 'number' | 'date' | 'select' | 'textarea' | 'password';
  required?: boolean;
  options?: SelectOption[];
  /** Number range, or the minimum length of a password. */
  min?: number;
  max?: number;
  maxLength?: number;
  hint?: string;
  placeholder?: string;
  disabled?: boolean;
  /** Send a select's value as a number (e.g. a term number). */
  numeric?: boolean;
}

export type FormValues = Record<string, string>;
export type SubmitValues = Record<string, string | number | null>;
/** The row being edited, or a few preset values; only the fields listed are read. */
type Initial = object;

/** A rule spanning fields, e.g. a last day after the first; returns the message and its field. */
export type CrossCheck = (values: FormValues) => { field: string; message: string } | null;

function schemaFor(fields: FieldSpec[], check?: CrossCheck) {
  const shape: Record<string, z.ZodType<string>> = {};
  for (const f of fields) {
    let s = z.string().trim();
    if (f.required) s = s.min(1, `${f.label} is required`);
    if (f.maxLength) s = s.max(f.maxLength, `Use at most ${f.maxLength} characters`);
    if (f.kind === 'password' && f.min) s = s.min(f.min, `Use at least ${f.min} characters`);
    let field: z.ZodType<string> = s;
    if (f.kind === 'number') {
      field = s
        .refine((v) => v === '' || /^-?\d+$/.test(v), 'Enter a whole number')
        .refine((v) => v === '' || f.min === undefined || Number(v) >= f.min, `Use ${f.min} or more`)
        .refine((v) => v === '' || f.max === undefined || Number(v) <= f.max, `Use ${f.max} or less`);
    }
    shape[f.name] = field;
  }
  return z.object(shape).superRefine((values, ctx) => {
    const problem = check?.(values as FormValues);
    if (problem) ctx.addIssue({ code: 'custom', path: [problem.field], message: problem.message });
  });
}

/** Form strings to the request body: numbers as numbers, an empty optional field as null. */
function toBody(fields: FieldSpec[], values: FormValues): SubmitValues {
  const body: SubmitValues = {};
  for (const f of fields) {
    const v = (values[f.name] ?? '').trim();
    body[f.name] = v === '' ? null : f.kind === 'number' || f.numeric ? Number(v) : v;
  }
  return body;
}

/**
 * The admin panel's create/edit dialog, driven by a list of fields so each entity states only
 * what it has. The backend validates again and its message is shown if it refuses.
 */
export function FormDialog(props: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  description?: string;
  fields: FieldSpec[];
  initial?: Initial;
  check?: CrossCheck;
  submitLabel?: string;
  success: string;
  onSubmit: (body: SubmitValues) => Promise<unknown>;
}) {
  return (
    <Dialog open={props.open} onOpenChange={props.onOpenChange}>
      <DialogContent title={props.title} description={props.description}>
        {/* Mounted only while open, so each opening starts from the row's current values. */}
        {props.open ? <FormBody {...props} /> : null}
      </DialogContent>
    </Dialog>
  );
}

function FormBody({
  onOpenChange,
  fields,
  initial,
  check,
  submitLabel = 'Save',
  success,
  onSubmit,
}: Parameters<typeof FormDialog>[0]) {
  const [failure, setFailure] = useState<string | null>(null);
  const schema = useMemo(() => schemaFor(fields, check), [fields, check]);
  const defaults = useMemo(() => {
    const source = (initial ?? {}) as Record<string, unknown>;
    return Object.fromEntries(fields.map((f) => [f.name, source[f.name] == null ? '' : String(source[f.name])]));
  }, [fields, initial]);
  const {
    register,
    control,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema) as unknown as Resolver<FormValues>,
    defaultValues: defaults,
  });

  const submit = async (values: FormValues) => {
    setFailure(null);
    try {
      await onSubmit(toBody(fields, values));
      toast.success(success);
      onOpenChange(false);
    } catch (e) {
      setFailure(errorMessage(e, 'Could not save'));
    }
  };

  return (
    <form onSubmit={handleSubmit(submit)} noValidate className="space-y-4">
      {fields.map((f) => {
        const id = `field-${f.name}`;
        const kind = f.kind ?? 'text';
        return (
          <div key={f.name}>
            <Label htmlFor={id}>
              {f.label}
              {f.required ? null : <span className="font-normal text-slate-400"> (optional)</span>}
            </Label>
            {kind === 'select' ? (
              <SelectField
                control={control}
                name={f.name}
                id={id}
                options={f.options ?? []}
                placeholder={f.placeholder}
                disabled={f.disabled}
              />
            ) : kind === 'textarea' ? (
              <Textarea id={id} rows={3} disabled={f.disabled} placeholder={f.placeholder} {...register(f.name)} />
            ) : kind === 'password' ? (
              <PasswordInput id={id} autoComplete="new-password" {...register(f.name)} />
            ) : (
              <Input
                id={id}
                type={kind === 'date' ? 'date' : 'text'}
                inputMode={kind === 'number' ? 'numeric' : undefined}
                disabled={f.disabled}
                placeholder={f.placeholder}
                {...register(f.name)}
              />
            )}
            {f.hint ? <p className="mt-1 text-xs text-slate-500">{f.hint}</p> : null}
            <FieldError>{errors[f.name]?.message}</FieldError>
          </div>
        );
      })}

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
          {submitLabel}
        </Button>
      </DialogFooter>
    </form>
  );
}

/** The usual cross-field rule: the last day is on or after the first. */
export const datesInOrder: CrossCheck = (v) =>
  v.startDate && v.endDate && v.endDate < v.startDate
    ? { field: 'endDate', message: 'The last day must be on or after the first' }
    : null;

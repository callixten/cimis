'use client';

import * as RadixSelect from '@radix-ui/react-select';
import { Controller, type Control, type FieldPath, type FieldValues } from 'react-hook-form';
import { Check, ChevronDown, ChevronUp } from 'lucide-react';

import { cn } from '@/lib/utils';

/**
 * The application's select control.
 *
 * <p>A listbox rather than a native `<select>`: the native control cannot be styled to match the
 * rest of the form, and on a desktop it renders an unstyled OS menu beside inputs that are not.
 * Radix keeps the part that matters — full keyboard support, type-ahead, and a real
 * `role="listbox"` for a screen reader — and renders a hidden native input underneath, so an
 * enclosing form still sees a value.
 *
 * <p>Mobile is the reason the native control was here before it, so the trigger and every option
 * keep a 44px tap target and the list scrolls inside itself rather than running off the screen.
 *
 * <p>Bound to react-hook-form through {@link SelectField}, not `register`: `register` wires a
 * change event from a DOM `<select>`, which this no longer is.
 */
/**
 * Radix reserves the empty string for "nothing chosen", so an option cannot carry it — but an
 * empty value is exactly how every filter here spells "All". The two are mapped across this
 * boundary instead of making each call site invent its own sentinel and remember to undo it.
 */
const EMPTY = '__empty__';

const toRadix = (value: string | undefined) => (value === '' ? EMPTY : value || undefined);
const fromRadix = (value: string) => (value === EMPTY ? '' : value);

export interface SelectOption {
  value: string;
  label: string;
  disabled?: boolean;
  /** Shown under the label, for a figure or a qualifier that would bloat the label. */
  hint?: string;
}

export function Select({
  value,
  onValueChange,
  options,
  placeholder = 'Choose one',
  disabled,
  id,
  className,
  'aria-invalid': ariaInvalid,
  'aria-label': ariaLabel,
}: {
  value: string | undefined;
  onValueChange: (value: string) => void;
  options: SelectOption[];
  placeholder?: string;
  disabled?: boolean;
  id?: string;
  className?: string;
  'aria-invalid'?: boolean;
  /** For a filter with no visible label of its own. */
  'aria-label'?: string;
}) {
  const chosen = options.find((option) => option.value === value);

  return (
    <RadixSelect.Root
      value={toRadix(value)}
      onValueChange={(next) => onValueChange(fromRadix(next))}
      disabled={disabled}
    >
      <RadixSelect.Trigger
        id={id}
        aria-invalid={ariaInvalid}
        aria-label={ariaLabel}
        className={cn(
          'flex h-11 w-full items-center justify-between gap-2 rounded-md border border-slate-300',
          'bg-white px-3 text-left text-sm text-slate-900 shadow-xs outline-none',
          'focus-visible:border-brand focus-visible:ring-2 focus-visible:ring-brand/30',
          'disabled:cursor-not-allowed disabled:bg-slate-50 disabled:text-slate-400',
          'aria-invalid:border-danger',
          className,
        )}
      >
        <RadixSelect.Value placeholder={placeholder}>
          {chosen ? <span className="truncate">{chosen.label}</span> : null}
        </RadixSelect.Value>
        <RadixSelect.Icon asChild>
          <ChevronDown className="h-4 w-4 shrink-0 text-slate-500" aria-hidden />
        </RadixSelect.Icon>
      </RadixSelect.Trigger>

      <RadixSelect.Portal>
        <RadixSelect.Content
          position="popper"
          sideOffset={4}
          className={cn(
            'z-50 max-h-72 min-w-[var(--radix-select-trigger-width)] overflow-hidden rounded-md',
            'border border-slate-200 bg-white shadow-lg',
          )}
        >
          <RadixSelect.ScrollUpButton className="flex h-6 items-center justify-center text-slate-500">
            <ChevronUp className="h-4 w-4" aria-hidden />
          </RadixSelect.ScrollUpButton>

          <RadixSelect.Viewport className="p-1">
            {options.map((option) => (
              <RadixSelect.Item
                key={option.value}
                value={option.value === '' ? EMPTY : option.value}
                disabled={option.disabled}
                className={cn(
                  'relative flex min-h-11 cursor-pointer select-none items-center gap-2 rounded-sm',
                  'py-2 pl-3 pr-9 text-sm text-slate-900 outline-none',
                  'data-[highlighted]:bg-slate-100',
                  'data-[disabled]:cursor-not-allowed data-[disabled]:text-slate-400',
                )}
              >
                <span className="min-w-0 flex-1">
                  <RadixSelect.ItemText>{option.label}</RadixSelect.ItemText>
                  {option.hint ? (
                    <span className="mt-0.5 block text-xs text-slate-500">{option.hint}</span>
                  ) : null}
                </span>
                <RadixSelect.ItemIndicator className="absolute right-3">
                  <Check className="h-4 w-4 text-brand" aria-hidden />
                </RadixSelect.ItemIndicator>
              </RadixSelect.Item>
            ))}
          </RadixSelect.Viewport>

          <RadixSelect.ScrollDownButton className="flex h-6 items-center justify-center text-slate-500">
            <ChevronDown className="h-4 w-4" aria-hidden />
          </RadixSelect.ScrollDownButton>
        </RadixSelect.Content>
      </RadixSelect.Portal>
    </RadixSelect.Root>
  );
}

/**
 * {@link Select} bound to react-hook-form.
 *
 * <p>A `Controller` rather than `register`, because `register` attaches a change handler to a DOM
 * `<select>` and there no longer is one. Everything else — validation, the resolver, `watch` —
 * behaves exactly as it did.
 */
export function SelectField<TValues extends FieldValues>({
  control,
  name,
  options,
  placeholder,
  disabled,
  id,
  numeric,
}: {
  control: Control<TValues>;
  name: FieldPath<TValues>;
  options: SelectOption[];
  placeholder?: string;
  disabled?: boolean;
  id?: string;
  /**
   * Store the chosen option as a number rather than a string, for a field whose schema expects
   * one. An empty choice becomes `undefined`, never `NaN` — the same trap `asNumber` exists to
   * avoid for a numeric text input.
   */
  numeric?: boolean;
}) {
  return (
    <Controller
      control={control}
      name={name}
      render={({ field, fieldState }) => (
        <Select
          id={id}
          value={field.value == null ? '' : String(field.value)}
          onValueChange={(next) =>
            field.onChange(numeric ? (next === '' ? undefined : Number(next)) : next)
          }
          options={options}
          placeholder={placeholder}
          disabled={disabled}
          aria-invalid={Boolean(fieldState.error)}
        />
      )}
    />
  );
}

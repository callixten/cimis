import type { FieldSpec } from '@/components/admin/FormDialog';

/** Whether the owner must replace an administrator-set password, or may keep using it. */
export const AFTER_SIGN_IN: FieldSpec = {
  name: 'afterSignIn',
  label: 'After they sign in',
  kind: 'select',
  required: true,
  options: [
    { value: 'MUST_CHANGE', label: 'They must change it', hint: 'Asked for a new password at the next sign-in' },
    { value: 'KEEP', label: 'They can keep using it', hint: 'No change asked; they may still change it later' },
  ],
};

export const TEMPORARY_PASSWORD: FieldSpec = {
  name: 'temporaryPassword',
  label: 'Temporary password',
  kind: 'password',
  required: true,
  min: 8,
  maxLength: 128,
  hint: 'Give it to the person in confidence.',
};

export const mustChange = (value: unknown) => value !== 'KEEP';

import coreWebVitals from 'eslint-config-next/core-web-vitals';
import typescript from 'eslint-config-next/typescript';

/**
 * Flat config, using eslint-config-next's own flat exports rather than FlatCompat - the
 * compat shim does not accept this version's schema.
 */
const eslintConfig = [
  ...coreWebVitals,
  ...typescript,
  {
    rules: {
      // Debug logging must not reach the build; deliberate error reporting still can.
      'no-console': ['error', { allow: ['warn', 'error'] }],
      // A warning, not an error: a file over 250 lines wants splitting, but should not block a
      // build while it is being written.
      'max-lines': ['warn', { max: 250, skipBlankLines: false, skipComments: false }],
      '@typescript-eslint/no-explicit-any': 'warn',
      '@typescript-eslint/no-unused-vars': ['error', { argsIgnorePattern: '^_' }],
    },
  },
  {
    // The 250-line cap exists to keep components splittable. A pure type-declaration file has
    // no logic to split and is more useful as one place to look, so it is exempt rather than
    // carrying a permanent warning nobody will act on.
    files: ['src/types/**/*.ts'],
    rules: { 'max-lines': 'off' },
  },
  {
    // react-hook-form's `watch()` returns a new function each render, which the React Compiler
    // lint flags as unmemoizable. It is how the library is meant to be used and there is no
    // alternative API for a subscribed field, so this is noise rather than a finding.
    files: ['**/*Dialog.tsx', '**/*Form.tsx', 'src/app/**/page.tsx'],
    rules: { 'react-hooks/incompatible-library': 'off' },
  },
  { ignores: ['.next/**', 'node_modules/**', 'next-env.d.ts'] },
];

export default eslintConfig;

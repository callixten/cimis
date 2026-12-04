import { useState } from 'react';

/** Open/closed state of a create-or-edit dialog: `row` null means "create". */
export function useEditor<T>() {
  const [open, setOpen] = useState(false);
  const [row, setRow] = useState<T | null>(null);
  return {
    open,
    row,
    setOpen,
    create: () => {
      setRow(null);
      setOpen(true);
    },
    edit: (next: T) => {
      setRow(next);
      setOpen(true);
    },
  };
}

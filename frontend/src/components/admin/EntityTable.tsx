'use client';

import { Plus } from 'lucide-react';

import { ActiveBadge, ActiveToggle } from '@/components/admin/ActiveToggle';
import { Button, Empty, ErrorState, SkeletonTable, TableWrapper, Td, Th, Tr } from '@/components/ui';
import { errorMessage } from '@/lib/api/client';
import { cn } from '@/lib/utils';

export interface Column<T> {
  header: string;
  cell: (row: T) => React.ReactNode;
  numeric?: boolean;
}

/**
 * A short admin list (one year's terms, the grades, the subjects): bounded by construction, so
 * not paginated. Rows can be selected to show their children in the next table.
 */
export function EntityTable<T extends { id: string; active: boolean }>({
  title,
  noun,
  rows,
  loading,
  error,
  onRetry,
  columns,
  nameOf,
  onAdd,
  extraActions,
  onEdit,
  onToggle,
  togglePending,
  selectedId,
  onSelect,
}: {
  title: string;
  noun: string;
  rows: T[] | undefined;
  loading?: boolean;
  error?: unknown;
  onRetry?: () => void;
  columns: Column<T>[];
  nameOf: (row: T) => string;
  onAdd?: () => void;
  /** Shown before the Add button, e.g. "Copy from last year". */
  extraActions?: React.ReactNode;
  onEdit: (row: T) => void;
  onToggle: (row: T, active: boolean) => Promise<unknown>;
  togglePending?: boolean;
  selectedId?: string;
  onSelect?: (row: T) => void;
}) {
  return (
    <section className="space-y-2">
      <div className="flex items-center justify-between gap-2">
        <h2 className="text-sm font-semibold text-slate-900">{title}</h2>
        <div className="flex flex-wrap items-center gap-2">
          {extraActions}
          {onAdd ? (
            <Button size="sm" variant="outline" onClick={onAdd}>
              <Plus className="h-4 w-4" aria-hidden />
              Add {noun}
            </Button>
          ) : null}
        </div>
      </div>
      {loading ? (
        <SkeletonTable />
      ) : error ? (
        <ErrorState message={errorMessage(error, `Could not load the ${noun}s`)} onRetry={onRetry} />
      ) : !rows || rows.length === 0 ? (
        <Empty title={`No ${noun}s yet`} />
      ) : (
        <TableWrapper className="rounded-md border border-slate-200">
          <thead>
            <tr>
              {columns.map((c) => (
                <Th key={c.header} numeric={c.numeric}>
                  {c.header}
                </Th>
              ))}
              <Th>Status</Th>
              <Th className="text-right">Actions</Th>
            </tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <Tr
                key={row.id}
                className={cn(onSelect && 'cursor-pointer', selectedId === row.id && 'bg-brand-light hover:bg-brand-light')}
                onClick={onSelect ? () => onSelect(row) : undefined}
                aria-selected={onSelect ? selectedId === row.id : undefined}
              >
                {columns.map((c) => (
                  <Td key={c.header} numeric={c.numeric}>
                    {c.cell(row)}
                  </Td>
                ))}
                <Td>
                  <ActiveBadge active={row.active} />
                </Td>
                <Td>
                  {/* Buttons inside a selectable row must not also select it. */}
                  <div className="flex justify-end gap-1" onClick={(e) => e.stopPropagation()}>
                    <Button size="sm" variant="outline" onClick={() => onEdit(row)}>
                      Edit
                    </Button>
                    <ActiveToggle
                      active={row.active}
                      name={nameOf(row)}
                      pending={togglePending}
                      onToggle={(active) => onToggle(row, active)}
                    />
                  </div>
                </Td>
              </Tr>
            ))}
          </tbody>
        </TableWrapper>
      )}
    </section>
  );
}

'use client';

import { useState } from 'react';

import { EntityTable } from '@/components/admin/EntityTable';
import { FormDialog, datesInOrder, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { useBreaks, useSaveAcademic, useSetAcademicActive, useTerms, useYears } from '@/hooks/rq/useAdminCurriculum';
import type { AcademicYear, CalendarBreak, Term } from '@/types/admin';
import { YearStatusCell } from './YearStatusCell';

const DATES: FieldSpec[] = [
  { name: 'startDate', label: 'First day', kind: 'date', required: true },
  { name: 'endDate', label: 'Last day', kind: 'date', required: true },
];
const YEAR_FIELDS: FieldSpec[] = [{ name: 'name', label: 'Name', required: true, maxLength: 20, placeholder: '2026/2027' }, ...DATES];
const TERM_FIELDS: FieldSpec[] = [
  {
    name: 'termNo',
    label: 'Term',
    kind: 'select',
    required: true,
    numeric: true,
    options: [1, 2, 3].map((n) => ({ value: String(n), label: `Term ${n}` })),
  },
  { name: 'name', label: 'Name', required: true, maxLength: 40, placeholder: 'Term 1' },
  ...DATES,
];
const BREAK_FIELDS: FieldSpec[] = [{ name: 'name', label: 'Name', required: true, maxLength: 100, placeholder: 'Mid-term break' }, ...DATES];

const range = (r: { startDate: string; endDate: string }) => `${r.startDate} → ${r.endDate}`;

/**
 * Years, their terms, and each term's breaks. Teaching days are the weekdays of a term minus its
 * breaks, so every change here moves pace and forecasts - the hooks refresh the teacher area.
 */
export function TermCalendarCard() {
  const years = useYears();
  const [yearId, setYearId] = useState<string>();
  const [termId, setTermId] = useState<string>();
  const terms = useTerms(yearId);
  const breaks = useBreaks(termId);
  const save = useSaveAcademic();
  const toggle = useSetAcademicActive();
  const year = useEditor<AcademicYear>();
  const term = useEditor<Term>();
  const brk = useEditor<CalendarBreak>();

  return (
    <div className="space-y-6">
      <EntityTable
        title="Academic years"
        noun="year"
        rows={years.data}
        loading={years.isLoading}
        error={years.error}
        onRetry={() => void years.refetch()}
        columns={[
          { header: 'Year', cell: (y) => <span className="font-medium text-slate-900">{y.name}</span> },
          { header: 'Dates', cell: range },
          {
            header: 'Year status',
            cell: (y) => <YearStatusCell year={y} current={years.data?.find((c) => c.status === 'CURRENT')} />,
          },
        ]}
        nameOf={(y) => y.name}
        onAdd={year.create}
        onEdit={year.edit}
        onToggle={(y, active) => toggle.mutateAsync({ kind: 'years', id: y.id, active })}
        togglePending={toggle.isPending}
        selectedId={yearId}
        onSelect={(y) => {
          setYearId(y.id);
          setTermId(undefined);
        }}
      />

      {yearId ? (
        <EntityTable
          title={`Terms of ${years.data?.find((y) => y.id === yearId)?.name ?? ''}`}
          noun="term"
          rows={terms.data}
          loading={terms.isLoading}
          error={terms.error}
          columns={[
            { header: 'Term', cell: (t) => <span className="font-medium text-slate-900">{t.name}</span> },
            { header: 'Dates', cell: range },
          ]}
          nameOf={(t) => t.name}
          onAdd={term.create}
          onEdit={term.edit}
          onToggle={(t, active) => toggle.mutateAsync({ kind: 'terms', id: t.id, active })}
          togglePending={toggle.isPending}
          selectedId={termId}
          onSelect={(t) => setTermId(t.id)}
        />
      ) : (
        <p className="text-sm text-slate-500">Choose a year to see its terms.</p>
      )}

      {termId ? (
        <EntityTable
          title="Breaks in the term (no teaching days)"
          noun="break"
          rows={breaks.data}
          loading={breaks.isLoading}
          error={breaks.error}
          columns={[
            { header: 'Break', cell: (b) => <span className="font-medium text-slate-900">{b.name}</span> },
            { header: 'Dates', cell: range },
          ]}
          nameOf={(b) => b.name}
          onAdd={brk.create}
          onEdit={brk.edit}
          onToggle={(b, active) => toggle.mutateAsync({ kind: 'breaks', id: b.id, active })}
          togglePending={toggle.isPending}
        />
      ) : null}

      <FormDialog
        open={year.open}
        onOpenChange={year.setOpen}
        title={year.row ? `Edit ${year.row.name}` : 'New academic year'}
        fields={YEAR_FIELDS}
        initial={year.row ?? undefined}
        check={datesInOrder}
        success="Academic year saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'years', id: year.row?.id, body })}
      />
      <FormDialog
        open={term.open}
        onOpenChange={term.setOpen}
        title={term.row ? `Edit ${term.row.name}` : 'New term'}
        description="A term lies inside its year and does not overlap another term."
        fields={TERM_FIELDS}
        initial={term.row ?? undefined}
        check={datesInOrder}
        success="Term saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'terms', id: term.row?.id, body: { ...body, academicYearId: yearId } })}
      />
      <FormDialog
        open={brk.open}
        onOpenChange={brk.setOpen}
        title={brk.row ? `Edit ${brk.row.name}` : 'New break'}
        description="A break lies inside its term. Its weekdays stop counting as teaching days."
        fields={BREAK_FIELDS}
        initial={brk.row ?? undefined}
        check={datesInOrder}
        success="Break saved"
        onSubmit={(body) => save.mutateAsync({ kind: 'breaks', id: brk.row?.id, body: { ...body, termId } })}
      />
    </div>
  );
}

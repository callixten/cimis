'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import {
  Button,
  Dialog,
  DialogClose,
  DialogContent,
  DialogFooter,
  FieldError,
  Label,
  Select,
  TableWrapper,
  Td,
  Th,
  Textarea,
  Tr,
} from '@/components/ui';
import { useBulkLessons } from '@/hooks/rq/useAdminCurriculum';
import { errorMessage } from '@/lib/api/client';
import type { Unit } from '@/types/admin';

const MAX_LESSONS = 50;

interface Parsed {
  title: string;
  plannedPeriods: number;
  problem: string | null;
}

/** One lesson per line: "Title" or "Title | periods" (periods default to 1). */
function parse(text: string): Parsed[] {
  return text
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => {
      const bar = line.lastIndexOf('|');
      const title = (bar >= 0 ? line.slice(0, bar) : line).trim();
      const raw = bar >= 0 ? line.slice(bar + 1).trim() : '1';
      const periods = Number(raw);
      const problem = !title
        ? 'Missing title'
        : title.length > 200
          ? 'Title over 200 characters'
          : !Number.isInteger(periods) || periods < 1 || periods > 200
            ? 'Periods must be 1 to 200'
            : null;
      return { title, plannedPeriods: Number.isInteger(periods) ? periods : 0, problem };
    });
}

/**
 * Type or paste a unit's lessons, one per line, and see them numbered before saving. All are
 * saved together, or none if a line is wrong.
 */
export function BulkLessonsDialog({ unit, firstNo, onClose }: { unit: Unit | null; firstNo: number; onClose: () => void }) {
  const [text, setText] = useState('');
  const [term, setTerm] = useState('1');
  const save = useBulkLessons();
  const lessons = parse(text);
  const invalid = lessons.some((l) => l.problem) || lessons.length > MAX_LESSONS;
  const totalPeriods = lessons.reduce((s, l) => s + l.plannedPeriods, 0);

  const close = () => {
    setText('');
    onClose();
  };

  const submit = async () => {
    if (!unit) return;
    try {
      const created = await save.mutateAsync({
        unitId: unit.id,
        body: {
          plannedTermNo: Number(term),
          lessons: lessons.map(({ title, plannedPeriods }) => ({ title, plannedPeriods })),
        },
      });
      toast.success(`Added ${created.length} lesson(s) to unit ${unit.unitNo}`);
      close();
    } catch (e) {
      toast.error(errorMessage(e, 'Could not add the lessons'));
    }
  };

  return (
    <Dialog open={unit !== null} onOpenChange={(open) => !open && close()}>
      <DialogContent
        className="sm:max-w-2xl"
        title={`Add several lessons to unit ${unit?.unitNo ?? ''}: ${unit?.title ?? ''}`}
        description="One lesson per line. Add the planned periods after a bar, e.g. “Adding fractions | 3”; without a bar a lesson gets 1 period."
      >
        <div className="space-y-3">
          <div className="grid gap-3 sm:grid-cols-[1fr_10rem]">
            <div className="space-y-1">
              <Label htmlFor="bulk-lessons">Lessons</Label>
              <Textarea
                id="bulk-lessons"
                rows={8}
                value={text}
                onChange={(e) => setText(e.target.value)}
                placeholder={'Equivalent fractions | 2\nAdding fractions | 3\nSubtracting fractions | 3'}
              />
            </div>
            <div className="space-y-1">
              <Label>Term</Label>
              <Select
                aria-label="Term"
                value={term}
                onValueChange={setTerm}
                options={[1, 2, 3].map((n) => ({ value: String(n), label: `Term ${n}` }))}
              />
            </div>
          </div>

          {lessons.length > 0 ? (
            <div className="max-h-64 overflow-y-auto">
              <TableWrapper className="rounded-md border border-slate-200">
                <thead>
                  <tr>
                    <Th>No.</Th>
                    <Th>Lesson</Th>
                    <Th numeric>Periods</Th>
                  </tr>
                </thead>
                <tbody>
                  {lessons.map((l, i) => (
                    <Tr key={i}>
                      <Td className="font-mono text-xs">
                        {unit?.unitNo}.{firstNo + i}
                      </Td>
                      <Td>
                        {l.title || <span className="text-slate-400">—</span>}
                        {l.problem ? <span className="ml-2 text-xs text-danger">{l.problem}</span> : null}
                      </Td>
                      <Td numeric>{l.plannedPeriods || '—'}</Td>
                    </Tr>
                  ))}
                </tbody>
              </TableWrapper>
            </div>
          ) : null}
          <p className="text-xs text-slate-500">
            {lessons.length} lesson(s) · {totalPeriods} periods · Term {term}
          </p>
          {lessons.length > MAX_LESSONS ? <FieldError>{`Add at most ${MAX_LESSONS} lessons at a time.`}</FieldError> : null}
        </div>

        <DialogFooter>
          <DialogClose asChild>
            <Button type="button" variant="outline">
              Cancel
            </Button>
          </DialogClose>
          <Button onClick={() => void submit()} disabled={lessons.length === 0 || invalid} loading={save.isPending}>
            Add {lessons.length || ''} lesson(s)
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

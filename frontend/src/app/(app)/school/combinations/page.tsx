'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import { PageHeader } from '@/components/layout/PageHeader';
import { Button, Empty, ErrorState, SkeletonCards } from '@/components/ui';
import { useSaveSchoolCombinations, useSchoolCombinations } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import type { SchoolCombinations } from '@/types/school';
import { LevelCard } from './LevelCard';

const offeredIds = (data: SchoolCombinations) =>
  new Set(data.levels.flatMap((l) => l.pathways.flatMap((p) => p.combinations.filter((c) => c.offered).map((c) => c.id))));

/**
 * The combinations (A-Level) and trades (TVET) the school offers, picked from the national list
 * the administrators keep. A class at those levels must follow one of them.
 */
export default function SchoolCombinationsPage() {
  const offer = useSchoolCombinations();
  const save = useSaveSchoolCombinations();
  // The ticks being edited; null until the user changes something, so fresh data shows as-is.
  const [draft, setDraft] = useState<Set<string> | null>(null);

  const saved = offer.data ? offeredIds(offer.data) : new Set<string>();
  const selected = draft ?? saved;
  const dirty = draft !== null && (draft.size !== saved.size || [...draft].some((id) => !saved.has(id)));

  const toggle = (id: string, on: boolean) => {
    const next = new Set(selected);
    if (on) next.add(id);
    else next.delete(id);
    setDraft(next);
  };

  const submit = () =>
    save.mutate([...selected], {
      onSuccess: () => {
        setDraft(null);
        toast.success('Combinations saved');
      },
      onError: (e) => toast.error(errorMessage(e, 'Could not save the combinations')),
    });

  return (
    <div className="space-y-4">
      <PageHeader
        title="Combinations & pathways"
        description="Tick what your school offers at each level. The list itself is set nationally; ask the National Administrator if one is missing."
        actions={
          <>
            {dirty ? (
              <Button variant="outline" onClick={() => setDraft(null)} disabled={save.isPending}>
                Undo changes
              </Button>
            ) : null}
            <Button onClick={submit} disabled={!dirty} loading={save.isPending}>
              Save
            </Button>
          </>
        }
      />
      {offer.isLoading ? (
        <SkeletonCards />
      ) : offer.isError ? (
        <ErrorState message={errorMessage(offer.error, 'Could not load the combinations')} onRetry={() => void offer.refetch()} />
      ) : offer.data && offer.data.levels.length > 0 ? (
        <div className="space-y-4">
          {offer.data.levels.map((level) => (
            <LevelCard key={level.levelId} level={level} selected={selected} onToggle={toggle} />
          ))}
        </div>
      ) : (
        <Empty
          title="No pathways yet"
          hint="The National or System Administrator has not set up any pathways or combinations."
        />
      )}
    </div>
  );
}

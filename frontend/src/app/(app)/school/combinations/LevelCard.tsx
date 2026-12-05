'use client';

import Link from 'next/link';

import { Badge, Card, CardContent, CardHeader, CardTitle } from '@/components/ui';
import type { SchoolCombinations } from '@/types/school';

type Level = SchoolCombinations['levels'][number];

/**
 * One level's pathways, each with a tick per combination. A level the school does not offer
 * is read-only until it is ticked in the school profile; a combination a class still follows
 * cannot be unticked (the server says which classes).
 */
export function LevelCard({
  level,
  selected,
  onToggle,
}: {
  level: Level;
  selected: Set<string>;
  onToggle: (id: string, on: boolean) => void;
}) {
  const count = level.pathways.reduce((n, p) => n + p.combinations.filter((c) => selected.has(c.id)).length, 0);

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle>{level.name}</CardTitle>
        {level.schoolOffersLevel ? (
          <Badge tone={count > 0 ? 'success' : 'warning'}>{count > 0 ? `${count} offered` : 'None offered'}</Badge>
        ) : (
          <Badge>Not offered by your school</Badge>
        )}
      </CardHeader>
      <CardContent className="space-y-4">
        {!level.schoolOffersLevel ? (
          <p className="rounded-md bg-slate-50 p-3 text-sm text-slate-600">
            Your school profile does not list {level.name}. Tick it in the{' '}
            <Link href="/school/profile" className="font-medium text-brand hover:underline">
              School profile
            </Link>{' '}
            to offer its combinations.
          </p>
        ) : null}
        {level.pathways.map((pathway) => (
          <fieldset key={pathway.id}>
            <legend className="mb-2 text-sm font-medium text-slate-900">
              {pathway.name} <span className="font-mono text-xs font-normal text-slate-500">{pathway.code}</span>
            </legend>
            {pathway.combinations.length === 0 ? (
              <p className="text-sm text-slate-500">No combinations in this pathway yet.</p>
            ) : (
              <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
                {pathway.combinations.map((c) => {
                  const locked = c.classes > 0 && selected.has(c.id);
                  return (
                    <label
                      key={c.id}
                      className="flex items-start gap-2 rounded-md border border-slate-200 p-2 text-sm text-slate-700 has-[:checked]:border-brand has-[:checked]:bg-brand-light"
                    >
                      <input
                        type="checkbox"
                        className="mt-0.5 h-4 w-4 accent-brand"
                        checked={selected.has(c.id)}
                        disabled={!level.schoolOffersLevel || locked}
                        onChange={(e) => onToggle(c.id, e.target.checked)}
                      />
                      <span>
                        <span className="font-mono font-medium text-slate-900">{c.code}</span> {c.name}
                        {c.classes > 0 ? (
                          <span className="block text-xs text-slate-500">
                            {c.classes} {c.classes === 1 ? 'class follows' : 'classes follow'} it
                          </span>
                        ) : null}
                      </span>
                    </label>
                  );
                })}
              </div>
            )}
          </fieldset>
        ))}
      </CardContent>
    </Card>
  );
}

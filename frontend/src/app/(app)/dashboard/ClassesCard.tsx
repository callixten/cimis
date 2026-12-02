import Link from 'next/link';

import { StatusBadge } from '@/components/progress/StatusBadge';
import { Card, CardContent, CardHeader, CardTitle, Empty, Progress } from '@/components/ui';
import { progressTone, weeks } from '@/lib/format';
import type { AssignmentProgress } from '@/types';

/** "My Classes & Subjects": one bar per class-and-subject, grouped by grade. */
export function ClassesCard({ assignments }: { assignments: AssignmentProgress[] }) {
  const grades = [...new Set(assignments.map((a) => a.gradeName))];

  return (
    <Card>
      <CardHeader>
        <CardTitle>My classes &amp; subjects</CardTitle>
      </CardHeader>
      <CardContent className="space-y-5">
        {assignments.length === 0 ? (
          <Empty title="No classes assigned" hint="Your head teacher assigns classes and subjects to you." />
        ) : (
          grades.map((grade) => (
            <div key={grade}>
              <p className="mb-2 text-sm font-semibold text-brand">{grade}</p>
              <ul className="space-y-3">
                {assignments
                  .filter((a) => a.gradeName === grade)
                  .map((a) => (
                    <li key={a.assignmentId}>
                      <Link
                        href={`/syllabus?assignment=${a.assignmentId}`}
                        className="block rounded-md p-1 -m-1 hover:bg-slate-50"
                      >
                        <div className="mb-1 flex items-center justify-between gap-2 text-sm">
                          <span className="truncate text-slate-800">
                            {a.subjectName} <span className="text-slate-400">· {a.classGroupName}</span>
                          </span>
                          <span className="shrink-0 text-xs text-slate-500 tabular-nums">
                            {a.topicsCompleted}/{a.topicsTotal} topics · {a.percent}%
                          </span>
                        </div>
                        <Progress value={a.percent} tone={progressTone(a.forecast.status)} label={a.subjectName} />
                        <div className="mt-1 flex items-center justify-between gap-2 text-xs text-slate-500">
                          <span>
                            {a.forecast.weeksNeeded !== null
                              ? `${weeks(a.forecast.weeksNeeded)} wks needed at ${a.forecast.averagePeriodsPerWeek}/wk`
                              : 'Not enough teaching yet to forecast'}
                          </span>
                          <StatusBadge status={a.forecast.status} />
                        </div>
                      </Link>
                    </li>
                  ))}
              </ul>
            </div>
          ))
        )}
      </CardContent>
    </Card>
  );
}

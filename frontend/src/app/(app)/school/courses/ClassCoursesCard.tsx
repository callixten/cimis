'use client';

import { useState } from 'react';
import { toast } from 'sonner';

import { Badge, Button, Card, CardContent, CardHeader, CardTitle, ConfirmDialog, Select, TableWrapper, Td, Th, Tr } from '@/components/ui';
import { useAssignCourse, useUnassignCourse } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import type { ClassCourses, CourseRow, LookupOption } from '@/types/school';

interface Pending {
  row: CourseRow;
  teacherId: string;
}

/**
 * One class's courses, each with a teacher picker. Picking a different teacher for a course that
 * already has one is a handover: it asks first, and the old teacher's records stay where they are.
 */
export function ClassCoursesCard({ group, teachers }: { group: ClassCourses; teachers: LookupOption[] }) {
  const assign = useAssignCourse();
  const unassign = useUnassignCourse();
  const [pending, setPending] = useState<Pending | null>(null);
  const [removing, setRemoving] = useState<CourseRow | null>(null);
  const options = teachers.map((t) => ({ value: t.id, label: t.name, hint: t.code }));
  const nameOf = (id: string) => teachers.find((t) => t.id === id)?.name ?? 'the teacher';

  const save = (row: CourseRow, teacherId: string) =>
    assign.mutate(
      { classGroupId: group.classGroupId, syllabusId: row.syllabusId, teacherUserId: teacherId },
      {
        onSuccess: () => {
          setPending(null);
          toast.success(`${row.subjectName} in ${group.className}: ${nameOf(teacherId)}`);
        },
        onError: (e) => toast.error(errorMessage(e, 'Could not allocate the course')),
      },
    );

  const choose = (row: CourseRow, teacherId: string) => {
    if (teacherId === row.teacherId) return;
    if (row.teacherId) setPending({ row, teacherId });
    else save(row, teacherId);
  };

  const unassigned = group.courses.filter((c) => !c.teacherId).length;

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle>
          {group.className}{' '}
          <span className="font-normal text-slate-500">
            · {group.gradeName}
            {group.combinationCode ? ` · ${group.combinationCode}` : ''}
          </span>
        </CardTitle>
        {unassigned > 0 ? <Badge tone="warning">{unassigned} without a teacher</Badge> : <Badge tone="success">All allocated</Badge>}
      </CardHeader>
      <CardContent>
        {group.courses.length === 0 ? (
          <p className="text-sm text-slate-500">
            The published curriculum has no courses for this grade yet. Ask the National or System Administrator.
          </p>
        ) : (
          <TableWrapper>
            <thead>
              <tr>
                <Th>Course</Th>
                <Th numeric>Periods / week</Th>
                <Th>Teacher</Th>
                <Th className="text-right">Actions</Th>
              </tr>
            </thead>
            <tbody>
              {group.courses.map((row) => (
                <Tr key={row.syllabusId}>
                  <Td>
                    <span className="font-medium text-slate-900">{row.subjectName}</span>{' '}
                    <span className="font-mono text-xs text-slate-500">{row.subjectCode}</span>
                  </Td>
                  <Td numeric>{row.periodsPerWeek}</Td>
                  <Td>
                    <div className="w-64">
                      <Select
                        aria-label={`Teacher of ${row.subjectName} in ${group.className}`}
                        value={row.teacherId ?? undefined}
                        onValueChange={(teacherId) => choose(row, teacherId)}
                        placeholder="Unassigned"
                        options={options}
                        disabled={assign.isPending}
                      />
                    </div>
                  </Td>
                  <Td>
                    <div className="flex justify-end">
                      {row.assignmentId ? (
                        <Button size="sm" variant="outline" onClick={() => setRemoving(row)}>
                          Remove
                        </Button>
                      ) : null}
                    </div>
                  </Td>
                </Tr>
              ))}
            </tbody>
          </TableWrapper>
        )}
      </CardContent>

      <ConfirmDialog
        open={pending !== null}
        onOpenChange={(open) => !open && setPending(null)}
        title={`Hand ${pending?.row.subjectName ?? ''} over to ${pending ? nameOf(pending.teacherId) : ''}?`}
        consequence={`${pending?.row.teacherName ?? 'The current teacher'} stops teaching ${pending?.row.subjectName ?? ''} in ${group.className}, and ${pending ? nameOf(pending.teacherId) : ''} continues from where they left off.`}
        detail="Lessons already recorded stay with the teacher who taught them and keep counting."
        confirmLabel="Hand over"
        pending={assign.isPending}
        onConfirm={() => pending && save(pending.row, pending.teacherId)}
      />
      <ConfirmDialog
        open={removing !== null}
        onOpenChange={(open) => !open && setRemoving(null)}
        title={`Remove ${removing?.teacherName ?? 'the teacher'} from ${removing?.subjectName ?? ''}?`}
        consequence={`${group.className} has no teacher for ${removing?.subjectName ?? 'this course'} until you choose one.`}
        detail="Lessons already recorded are kept."
        confirmLabel="Remove"
        tone="danger"
        pending={unassign.isPending}
        onConfirm={() =>
          removing?.assignmentId &&
          unassign.mutate(removing.assignmentId, {
            onSuccess: () => {
              setRemoving(null);
              toast.success('Course allocation removed');
            },
            onError: (e) => toast.error(errorMessage(e, 'Could not remove the allocation')),
          })
        }
      />
    </Card>
  );
}

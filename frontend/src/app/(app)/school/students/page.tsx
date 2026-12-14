'use client';

import { useDeferredValue, useState } from 'react';
import { Plus } from 'lucide-react';

import { ActiveBadge, ActiveToggle } from '@/components/admin/ActiveToggle';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { PageHeader } from '@/components/layout/PageHeader';
import {
  Button,
  Card,
  CardContent,
  Empty,
  ErrorState,
  Input,
  Pagination,
  Select,
  SkeletonTable,
  TableWrapper,
  Td,
  Th,
  Tr,
} from '@/components/ui';
import { useAcademicYear } from '@/context/AcademicYearContext';
import { useSaveStudent, useSchoolClasses, useSetStudentActive, useStudents } from '@/hooks/rq/useSchool';
import { errorMessage } from '@/lib/api/client';
import type { Student } from '@/types/school';

const SEX = [
  { value: 'F', label: 'Female' },
  { value: 'M', label: 'Male' },
];
const ALL_CLASSES = '__all';

export default function SchoolStudentsPage() {
  const { year, yearId } = useAcademicYear();
  const [q, setQ] = useState('');
  // A class filter belongs to one year: switching year in the header drops it.
  const [classPick, setClassPick] = useState({ yearId, classId: ALL_CLASSES });
  const classId = classPick.yearId === yearId ? classPick.classId : ALL_CLASSES;
  const setClassId = (next: string) => setClassPick({ yearId, classId: next });
  const [page, setPage] = useState(0);
  const filters = useDeferredValue({
    academicYearId: yearId,
    q,
    classGroupId: classId === ALL_CLASSES ? undefined : classId,
  });
  const students = useStudents(filters, page);
  const classes = useSchoolClasses(yearId);
  const save = useSaveStudent();
  const toggle = useSetStudentActive();
  const editor = useEditor<Student>();

  const classOptions = (classes.data ?? []).filter((c) => c.active).map((c) => ({ value: c.id, label: c.name }));
  const fields: FieldSpec[] = [
    { name: 'studentCode', label: 'Student code', required: true, maxLength: 20, hint: 'Unique within your school' },
    { name: 'fullName', label: 'Full name', required: true, maxLength: 150 },
    { name: 'sex', label: 'Sex', kind: 'select', required: true, options: SEX },
    { name: 'dateOfBirth', label: 'Date of birth', kind: 'date' },
    { name: 'guardianPhone', label: 'Guardian phone', maxLength: 20 },
    { name: 'classGroupId', label: 'Class this year', kind: 'select', options: classOptions, placeholder: 'Not placed yet' },
  ];

  return (
    <div className="space-y-4">
      <PageHeader
        title="Students"
        description={`Your school's students and their classes in ${year?.name ?? 'the selected year'}. A student is in one class per academic year; moving them keeps the history.`}
        actions={
          <Button onClick={editor.create} disabled={!yearId}>
            <Plus className="h-4 w-4" aria-hidden />
            New student
          </Button>
        }
      />
      <Card>
        <CardContent className="space-y-4 pt-4">
          <div className="flex flex-wrap gap-2">
            <div className="min-w-48 flex-1">
              <Input
                type="search"
                aria-label="Search students"
                placeholder="Search name or student code"
                value={q}
                onChange={(e) => {
                  setQ(e.target.value);
                  setPage(0);
                }}
              />
            </div>
            <div className="w-48">
              <Select
                aria-label="Class"
                value={classId}
                onValueChange={(next) => {
                  setClassId(next);
                  setPage(0);
                }}
                options={[{ value: ALL_CLASSES, label: 'All classes' }, ...classOptions]}
              />
            </div>
          </div>
          {students.isLoading || !yearId ? (
            <SkeletonTable />
          ) : students.isError ? (
            <ErrorState message={errorMessage(students.error, 'Could not load the students')} onRetry={() => void students.refetch()} />
          ) : students.data && students.data.content.length > 0 ? (
            <>
              <TableWrapper>
                <thead>
                  <tr>
                    <Th>Code</Th>
                    <Th>Name</Th>
                    <Th>Sex</Th>
                    <Th>Date of birth</Th>
                    <Th>Class</Th>
                    <Th>Guardian phone</Th>
                    <Th>Status</Th>
                    <Th className="text-right">Actions</Th>
                  </tr>
                </thead>
                <tbody>
                  {students.data.content.map((s) => (
                    <Tr key={s.id}>
                      <Td className="font-mono text-xs">{s.studentCode}</Td>
                      <Td className="font-medium text-slate-900">{s.fullName}</Td>
                      <Td>{s.sex === 'F' ? 'Female' : 'Male'}</Td>
                      <Td>{s.dateOfBirth ?? '—'}</Td>
                      <Td>{s.classGroupName ?? <span className="text-amber-700">Not placed</span>}</Td>
                      <Td>{s.guardianPhone ?? '—'}</Td>
                      <Td>
                        <ActiveBadge active={s.active} />
                      </Td>
                      <Td>
                        <div className="flex justify-end gap-1">
                          <Button size="sm" variant="outline" onClick={() => editor.edit(s)}>
                            Edit
                          </Button>
                          <ActiveToggle
                            active={s.active}
                            name={s.fullName}
                            consequence="The student leaves the active roster; their record stays."
                            pending={toggle.isPending}
                            onToggle={(active) => toggle.mutateAsync({ id: s.id, active })}
                          />
                        </div>
                      </Td>
                    </Tr>
                  ))}
                </tbody>
              </TableWrapper>
              <Pagination
                page={page}
                totalPages={students.data.totalPages}
                totalElements={students.data.totalElements}
                onPageChange={setPage}
              />
            </>
          ) : (
            <Empty title="No students match" hint="Register a student with New student." />
          )}
        </CardContent>
      </Card>

      <FormDialog
        open={editor.open}
        onOpenChange={editor.setOpen}
        title={editor.row ? `Edit ${editor.row.fullName}` : 'New student'}
        fields={fields}
        initial={editor.row ?? { classGroupId: classId === ALL_CLASSES ? '' : classId }}
        submitLabel={editor.row ? 'Save changes' : 'Register student'}
        success={editor.row ? 'Student saved' : 'Student registered'}
        onSubmit={(body) => save.mutateAsync({ id: editor.row?.id, body })}
      />
    </div>
  );
}

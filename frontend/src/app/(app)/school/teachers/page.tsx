'use client';

import { useDeferredValue, useState } from 'react';
import { Plus } from 'lucide-react';
import { toast } from 'sonner';

import { ActiveBadge, ActiveToggle } from '@/components/admin/ActiveToggle';
import { FormDialog, type FieldSpec } from '@/components/admin/FormDialog';
import { useEditor } from '@/components/admin/useEditor';
import { PageHeader } from '@/components/layout/PageHeader';
import { CopyFromLastYearButton } from '@/components/school/CopyFromLastYearButton';
import {
  Badge,
  Button,
  Card,
  CardContent,
  ConfirmDialog,
  Empty,
  ErrorState,
  Input,
  Pagination,
  SkeletonTable,
  TableWrapper,
  Td,
  Th,
  Tr,
} from '@/components/ui';
import { useLeaveYear, useResetStaffPassword, useSaveStaff, useSetStaffActive, useStaff } from '@/hooks/rq/useSchool';
import { useAcademicYear } from '@/context/AcademicYearContext';
import { errorMessage } from '@/lib/api/client';
import type { Staff } from '@/types/school';

const POSITIONS = [
  { value: 'TEACHER', label: 'Teacher' },
  { value: 'DOS', label: 'Director of Studies (DOS)', hint: 'Also validates lessons' },
];
const PROFILE: FieldSpec[] = [
  { name: 'fullName', label: 'Full name', required: true, maxLength: 150 },
  { name: 'position', label: 'Position', kind: 'select', required: true, options: POSITIONS },
  { name: 'phone', label: 'Phone', maxLength: 20 },
  { name: 'email', label: 'Email', maxLength: 150 },
];
const NEW_ACCOUNT: FieldSpec[] = [
  { name: 'username', label: 'Username', required: true, maxLength: 64, hint: 'Letters, digits, dots, dashes or underscores' },
  { name: 'temporaryPassword', label: 'Temporary password', kind: 'password', required: true, min: 8, maxLength: 128, hint: 'They must replace it when they first sign in.' },
  ...PROFILE,
];
const RESET: FieldSpec[] = [
  { name: 'temporaryPassword', label: 'Temporary password', kind: 'password', required: true, min: 8, maxLength: 128 },
];

export default function SchoolTeachersPage() {
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const filters = useDeferredValue({ q });
  const staff = useStaff(filters, page);
  const save = useSaveStaff();
  const toggle = useSetStaffActive();
  const reset = useResetStaffPassword();
  const editor = useEditor<Staff>();
  const [resetting, setResetting] = useState<Staff | null>(null);
  const [leaving, setLeaving] = useState<Staff | null>(null);
  const leave = useLeaveYear();
  const { year } = useAcademicYear();

  const confirmLeave = async () => {
    if (!leaving) return;
    try {
      await leave.mutateAsync(leaving.id);
      toast.success(`${leaving.fullName} removed from the ${year?.name ?? ''} staff`);
      setLeaving(null);
    } catch (e) {
      toast.error(errorMessage(e, 'Could not remove them from this year'));
    }
  };

  return (
    <div className="space-y-4">
      <PageHeader
        title="Teachers"
        description={`The teachers and DOS on your school's staff in ${year?.name ?? 'the selected year'}. A new account signs in with the temporary password you give and must replace it.`}
        actions={
          <div className="flex flex-wrap gap-2">
            <CopyFromLastYearButton kind="teachers" />
            <Button onClick={editor.create}>
              <Plus className="h-4 w-4" aria-hidden />
              New teacher
            </Button>
          </div>
        }
      />
      <Card>
        <CardContent className="space-y-4 pt-4">
          <Input
            type="search"
            aria-label="Search teachers"
            placeholder="Search name or username"
            value={q}
            onChange={(e) => {
              setQ(e.target.value);
              setPage(0);
            }}
          />
          {staff.isLoading ? (
            <SkeletonTable />
          ) : staff.isError ? (
            <ErrorState message={errorMessage(staff.error, 'Could not load the teachers')} onRetry={() => void staff.refetch()} />
          ) : staff.data && staff.data.content.length > 0 ? (
            <>
              <TableWrapper>
                <thead>
                  <tr>
                    <Th>Name</Th>
                    <Th>Username</Th>
                    <Th>Position</Th>
                    <Th>Contact</Th>
                    <Th>Status</Th>
                    <Th className="text-right">Actions</Th>
                  </tr>
                </thead>
                <tbody>
                  {staff.data.content.map((s) => {
                    const head = s.position === 'HEAD_TEACHER';
                    return (
                      <Tr key={s.id}>
                        <Td className="font-medium text-slate-900">{s.fullName}</Td>
                        <Td className="font-mono text-xs">{s.username}</Td>
                        <Td>
                          <Badge tone={head ? 'brand' : s.position === 'DOS' ? 'info' : 'neutral'}>{s.positionLabel}</Badge>
                        </Td>
                        <Td className="text-xs text-slate-500">{[s.phone, s.email].filter(Boolean).join(' · ') || '—'}</Td>
                        <Td>
                          <div className="flex flex-wrap gap-1">
                            <ActiveBadge active={s.active} />
                            {s.mustChangePassword ? <Badge tone="warning">Password pending</Badge> : null}
                          </div>
                        </Td>
                        <Td>
                          {head ? (
                            <p className="text-right text-xs text-slate-400">Managed by the administrator</p>
                          ) : (
                            <div className="flex justify-end gap-1">
                              <Button size="sm" variant="outline" onClick={() => editor.edit(s)}>
                                Edit
                              </Button>
                              <Button size="sm" variant="outline" onClick={() => setResetting(s)}>
                                Reset password
                              </Button>
                              <Button size="sm" variant="ghost" onClick={() => setLeaving(s)}>
                                Remove from {year?.name}
                              </Button>
                              <ActiveToggle
                                active={s.active}
                                name={s.fullName}
                                consequence="They are signed out at once and cannot sign in until reactivated."
                                pending={toggle.isPending}
                                onToggle={(active) => toggle.mutateAsync({ id: s.id, active })}
                              />
                            </div>
                          )}
                        </Td>
                      </Tr>
                    );
                  })}
                </tbody>
              </TableWrapper>
              <Pagination
                page={page}
                totalPages={staff.data.totalPages}
                totalElements={staff.data.totalElements}
                onPageChange={setPage}
              />
            </>
          ) : (
            <Empty
              title="No staff in this year yet"
              hint="Bring last year's staff with Copy from last year, or register a teacher with New teacher."
            />
          )}
        </CardContent>
      </Card>

      <FormDialog
        open={editor.open}
        onOpenChange={editor.setOpen}
        title={editor.row ? `Edit ${editor.row.fullName}` : 'New teacher'}
        description={editor.row ? 'A change of position signs the person out.' : undefined}
        fields={editor.row ? PROFILE : NEW_ACCOUNT}
        initial={editor.row ?? { position: 'TEACHER' }}
        submitLabel={editor.row ? 'Save changes' : 'Create account'}
        success={editor.row ? 'Teacher saved' : 'Teacher account created'}
        onSubmit={(body) => save.mutateAsync({ id: editor.row?.id, body })}
      />
      <ConfirmDialog
        open={leaving !== null}
        onOpenChange={(open) => !open && setLeaving(null)}
        title={`Remove ${leaving?.fullName ?? ''} from ${year?.name ?? 'this year'}?`}
        consequence="They leave this year's staff list and course-allocation pickers. Their account and earlier years stay."
        detail="Hand their courses to another teacher first."
        confirmLabel="Remove from this year"
        tone="danger"
        pending={leave.isPending}
        onConfirm={() => void confirmLeave()}
      />
      <FormDialog
        open={resetting !== null}
        onOpenChange={(open) => !open && setResetting(null)}
        title={`Reset the password of ${resetting?.fullName ?? ''}`}
        description="Their current sessions end at once. They must replace this password when they next sign in."
        fields={RESET}
        submitLabel="Reset password"
        success="Password reset"
        onSubmit={(body) => reset.mutateAsync({ id: resetting!.id, temporaryPassword: String(body.temporaryPassword) })}
      />
    </div>
  );
}

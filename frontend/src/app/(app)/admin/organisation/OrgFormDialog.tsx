'use client';

import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

import { OrgCascade, chosenUnit, type OrgPath } from '@/components/admin/OrgCascade';
import { Button, Dialog, DialogClose, DialogContent, DialogFooter, FieldError, Input, Label } from '@/components/ui';
import { useSaveOrgUnit } from '@/hooks/rq/useAdminOrg';
import { errorMessage } from '@/lib/api/client';
import type { OrgUnit, OrgUnitKind, UnitLevel } from '@/types/admin';

export const PARENT: Record<UnitLevel, OrgUnitKind> = { DISTRICT: 'PROVINCE', SECTOR: 'DISTRICT', SCHOOL: 'SECTOR' };
export const NOUN: Record<OrgUnitKind, string> = {
  PROVINCE: 'province',
  DISTRICT: 'district',
  SECTOR: 'sector',
  SCHOOL: 'school',
};

const schema = z.object({
  code: z.string().trim().min(1, 'Enter a code').max(16, 'Use at most 16 characters'),
  name: z.string().trim().min(1, 'Enter a name').max(150, 'Use at most 150 characters'),
});
type Values = z.infer<typeof schema>;

/**
 * Create or edit a district, sector or school. The address is chosen top-down - a school's
 * province, district and sector - and only the last one is sent: the rest follow from it.
 */
export function OrgFormDialog({
  level,
  unit,
  preset,
  open,
  onOpenChange,
}: {
  level: UnitLevel;
  unit: OrgUnit | null;
  /** Where a new unit starts, e.g. the list's current filter. */
  preset: OrgPath;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent
        title={unit ? `Edit ${unit.name}` : `New ${NOUN[level]}`}
        description={`Choose where the ${NOUN[level]} is, then its code and name.`}
      >
        {open ? <OrgForm level={level} unit={unit} preset={preset} onDone={() => onOpenChange(false)} /> : null}
      </DialogContent>
    </Dialog>
  );
}

function OrgForm({ level, unit, preset, onDone }: { level: UnitLevel; unit: OrgUnit | null; preset: OrgPath; onDone: () => void }) {
  const save = useSaveOrgUnit();
  const parentLevel = PARENT[level];
  const [path, setPath] = useState<OrgPath>(
    unit
      ? { provinceId: unit.provinceId ?? '', districtId: unit.districtId ?? '', sectorId: unit.sectorId ?? '', schoolId: '' }
      : preset,
  );
  const [pathError, setPathError] = useState<string | null>(null);
  const [failure, setFailure] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<Values>({ resolver: zodResolver(schema), defaultValues: { code: unit?.code ?? '', name: unit?.name ?? '' } });

  const submit = async (v: Values) => {
    setFailure(null);
    const parentId = chosenUnit(parentLevel, path);
    if (!parentId) {
      setPathError(`Choose the ${NOUN[parentLevel]}`);
      return;
    }
    setPathError(null);
    try {
      await save.mutateAsync({ level, id: unit?.id, body: { code: v.code, name: v.name, parentId } });
      toast.success(unit ? `${v.name} saved` : `${v.name} created`);
      onDone();
    } catch (e) {
      setFailure(errorMessage(e, 'Could not save'));
    }
  };

  return (
    <form onSubmit={handleSubmit(submit)} noValidate className="space-y-4">
      <div>
        <OrgCascade depth={parentLevel} value={path} onChange={setPath} idPrefix="org-form" />
        <FieldError>{pathError ?? undefined}</FieldError>
      </div>
      <div className="grid gap-4 sm:grid-cols-[10rem_1fr]">
        <div>
          <Label htmlFor="org-code">Code</Label>
          <Input id="org-code" autoCapitalize="characters" {...register('code')} />
          <FieldError>{errors.code?.message}</FieldError>
        </div>
        <div>
          <Label htmlFor="org-name">Name</Label>
          <Input id="org-name" {...register('name')} />
          <FieldError>{errors.name?.message}</FieldError>
        </div>
      </div>

      {failure ? (
        <p className="rounded-md bg-red-50 p-3 text-sm text-red-700" role="alert">
          {failure}
        </p>
      ) : null}

      <DialogFooter>
        <DialogClose asChild>
          <Button type="button" variant="outline">
            Cancel
          </Button>
        </DialogClose>
        <Button type="submit" loading={isSubmitting}>
          {unit ? 'Save changes' : `Create ${NOUN[level]}`}
        </Button>
      </DialogFooter>
    </form>
  );
}

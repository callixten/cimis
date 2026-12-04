'use client';

import { Label, Select } from '@/components/ui';
import { useOrgLookup } from '@/hooks/rq/useAdminOrg';
import type { OrgOption, OrgUnitKind } from '@/types/admin';

export interface OrgPath {
  provinceId: string;
  districtId: string;
  sectorId: string;
  schoolId: string;
}

export const EMPTY_PATH: OrgPath = { provinceId: '', districtId: '', sectorId: '', schoolId: '' };

const DEPTH: Record<OrgUnitKind, number> = { PROVINCE: 0, DISTRICT: 1, SECTOR: 2, SCHOOL: 3 };

const options = (data: OrgOption[] | undefined) => (data ?? []).map((o) => ({ value: o.id, label: o.name, hint: o.code }));

/**
 * Province, then district, sector and school - as deep as `depth`. The province only narrows the
 * district list (all 30 show without one); sectors and schools load once their parent is chosen,
 * and changing a unit clears everything below it.
 *
 * @param allowAny add an "All …" entry to each list, for a filter rather than a choice
 */
export function OrgCascade({
  depth,
  value,
  onChange,
  idPrefix,
  allowAny = false,
  disabled = false,
  className = 'space-y-3',
}: {
  depth: OrgUnitKind;
  value: OrgPath;
  onChange: (next: OrgPath) => void;
  idPrefix: string;
  allowAny?: boolean;
  disabled?: boolean;
  className?: string;
}) {
  const levels = DEPTH[depth];
  const provinces = useOrgLookup('PROVINCE');
  const districts = useOrgLookup('DISTRICT', value.provinceId || undefined);
  const sectors = useOrgLookup('SECTOR', levels >= 2 ? value.districtId || undefined : undefined);
  const schools = useOrgLookup('SCHOOL', levels >= 3 ? value.sectorId || undefined : undefined);
  const any = (label: string) => (allowAny ? [{ value: '', label }] : []);

  const field = (key: keyof OrgPath, label: string, list: OrgOption[] | undefined, placeholder: string,
    next: (v: string) => OrgPath, off = false) => (
    <div>
      <Label htmlFor={`${idPrefix}-${key}`}>{label}</Label>
      <Select
        id={`${idPrefix}-${key}`}
        value={value[key]}
        disabled={disabled || off}
        onValueChange={(v) => onChange(next(v))}
        options={[...any(`All ${label.toLowerCase()}s`), ...options(list)]}
        placeholder={placeholder}
      />
    </div>
  );

  return (
    <div className={className}>
      {field('provinceId', 'Province', provinces.data, 'Any province',
        (provinceId) => ({ provinceId, districtId: '', sectorId: '', schoolId: '' }))}
      {levels >= 1
        ? field('districtId', 'District', districts.data, districts.isLoading ? 'Loading…' : 'Choose a district',
          (districtId) => ({ ...value, districtId, sectorId: '', schoolId: '' }))
        : null}
      {levels >= 2
        ? field('sectorId', 'Sector', sectors.data, value.districtId ? 'Choose a sector' : 'Choose a district first',
          (sectorId) => ({ ...value, sectorId, schoolId: '' }), !value.districtId)
        : null}
      {levels >= 3
        ? field('schoolId', 'School', schools.data, value.sectorId ? 'Choose a school' : 'Choose a sector first',
          (schoolId) => ({ ...value, schoolId }), !value.sectorId)
        : null}
    </div>
  );
}

/** The id of the deepest unit the cascade needs for this level. */
export function chosenUnit(depth: OrgUnitKind, path: OrgPath): string {
  return { PROVINCE: path.provinceId, DISTRICT: path.districtId, SECTOR: path.sectorId, SCHOOL: path.schoolId }[depth];
}

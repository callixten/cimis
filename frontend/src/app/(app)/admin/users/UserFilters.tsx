'use client';

import { Input, Select } from '@/components/ui';
import { useRoles } from '@/hooks/rq/useAdminUsers';
import { useOrgLookup } from '@/hooks/rq/useAdminOrg';
import type { Role } from '@/types';
import type { EntityState, UserFilters as Filters } from '@/types/admin';

export function UserFilters({ value, onChange }: { value: Filters; onChange: (next: Filters) => void }) {
  const roles = useRoles();
  const districts = useOrgLookup('DISTRICT');

  return (
    <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-4">
      <Input
        type="search"
        aria-label="Search accounts"
        placeholder="Search name, username or email"
        value={value.q ?? ''}
        onChange={(e) => onChange({ ...value, q: e.target.value })}
      />
      <Select
        aria-label="Role"
        value={value.role ?? ''}
        onValueChange={(role) => onChange({ ...value, role: role as Role | '' })}
        options={[{ value: '', label: 'All roles' }, ...(roles.data ?? []).map((r) => ({ value: r.role, label: r.label }))]}
      />
      <Select
        aria-label="District"
        value={value.districtId ?? ''}
        onValueChange={(districtId) => onChange({ ...value, districtId })}
        options={[{ value: '', label: 'All districts' }, ...(districts.data ?? []).map((d) => ({ value: d.id, label: d.name }))]}
      />
      <Select
        aria-label="State"
        value={value.state ?? ''}
        onValueChange={(state) => onChange({ ...value, state: state as EntityState | '' })}
        options={[
          { value: '', label: 'Active and inactive' },
          { value: 'ACTIVE', label: 'Active' },
          { value: 'INACTIVE', label: 'Inactive' },
        ]}
      />
    </div>
  );
}

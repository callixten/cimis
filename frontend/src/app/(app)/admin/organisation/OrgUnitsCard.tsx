'use client';

import { useDeferredValue, useState } from 'react';
import { Plus } from 'lucide-react';

import { ActiveBadge, ActiveToggle } from '@/components/admin/ActiveToggle';
import { EMPTY_PATH, OrgCascade, type OrgPath } from '@/components/admin/OrgCascade';
import { useEditor } from '@/components/admin/useEditor';
import { Button, Empty, ErrorState, Input, Pagination, SkeletonTable, TableWrapper, Td, Th, Tr } from '@/components/ui';
import { useOrgUnits, useSetOrgUnitActive } from '@/hooks/rq/useAdminOrg';
import { errorMessage } from '@/lib/api/client';
import type { OrgUnit, OrgUnitKind } from '@/types/admin';
import { NOUN, OrgFormDialog, PARENT } from './OrgFormDialog';

/** The address columns a level shows: the levels above it. */
const ADDRESS: Record<OrgUnitKind, { header: string; cell: (u: OrgUnit) => string | null }[]> = {
  PROVINCE: [],
  DISTRICT: [{ header: 'Province', cell: (u) => u.provinceName }],
  SECTOR: [
    { header: 'Province', cell: (u) => u.provinceName },
    { header: 'District', cell: (u) => u.districtName },
  ],
  SCHOOL: [
    { header: 'Province', cell: (u) => u.provinceName },
    { header: 'District', cell: (u) => u.districtName },
    { header: 'Sector', cell: (u) => u.sectorName },
  ],
};

/**
 * One level of the organisation. Every row shows its address, and the list narrows by any unit
 * above it. Provinces are fixed reference data and read-only.
 */
export function OrgUnitsCard({ level }: { level: OrgUnitKind }) {
  // Provinces are read-only; every other level can be added to and edited.
  const editable = level === 'PROVINCE' ? null : level;
  const [q, setQ] = useState('');
  const [path, setPath] = useState<OrgPath>(EMPTY_PATH);
  const [page, setPage] = useState(0);
  const editor = useEditor<OrgUnit>();
  const setActive = useSetOrgUnitActive();

  const filters = useDeferredValue({
    q,
    provinceId: path.provinceId || undefined,
    districtId: path.districtId || undefined,
    sectorId: path.sectorId || undefined,
  });
  const units = useOrgUnits(level, filters, page);
  const columns = ADDRESS[level];

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-end gap-2">
        <div className="min-w-48 flex-1">
          <Input
            type="search"
            aria-label={`Search ${NOUN[level]}s`}
            placeholder="Search code or name"
            value={q}
            onChange={(e) => {
              setQ(e.target.value);
              setPage(0);
            }}
          />
        </div>
        {editable ? (
          <>
            <OrgCascade
              depth={PARENT[editable]}
              value={path}
              allowAny
              idPrefix={`filter-${level}`}
              className="contents [&>div]:w-44"
              onChange={(next) => {
                setPath(next);
                setPage(0);
              }}
            />
            <Button onClick={editor.create}>
              <Plus className="h-4 w-4" aria-hidden />
              New {NOUN[level]}
            </Button>
          </>
        ) : null}
      </div>

      {units.isLoading ? (
        <SkeletonTable />
      ) : units.isError ? (
        <ErrorState message={errorMessage(units.error, 'Could not load the list')} onRetry={() => void units.refetch()} />
      ) : units.data && units.data.content.length > 0 ? (
        <>
          <TableWrapper>
            <thead>
              <tr>
                <Th>Code</Th>
                <Th>Name</Th>
                {columns.map((c) => (
                  <Th key={c.header}>{c.header}</Th>
                ))}
                <Th>Status</Th>
                {editable ? <Th className="text-right">Actions</Th> : null}
              </tr>
            </thead>
            <tbody>
              {units.data.content.map((u) => (
                <Tr key={u.id}>
                  <Td className="font-mono text-xs">{u.code}</Td>
                  <Td className="font-medium text-slate-900">{u.name}</Td>
                  {columns.map((c) => (
                    <Td key={c.header}>{c.cell(u) ?? '—'}</Td>
                  ))}
                  <Td>
                    <ActiveBadge active={u.active} />
                  </Td>
                  {editable ? (
                    <Td>
                      <div className="flex justify-end gap-1">
                        <Button size="sm" variant="outline" onClick={() => editor.edit(u)}>
                          Edit
                        </Button>
                        <ActiveToggle
                          active={u.active}
                          name={u.name}
                          pending={setActive.isPending}
                          onToggle={(active) => setActive.mutateAsync({ level: editable, id: u.id, active })}
                        />
                      </div>
                    </Td>
                  ) : null}
                </Tr>
              ))}
            </tbody>
          </TableWrapper>
          <Pagination
            page={page}
            totalPages={units.data.totalPages}
            totalElements={units.data.totalElements}
            onPageChange={setPage}
          />
        </>
      ) : (
        <Empty title={`No ${NOUN[level]}s match`} hint="Change the search or the filters." />
      )}

      {editable ? (
        <OrgFormDialog level={editable} unit={editor.row} preset={path} open={editor.open} onOpenChange={editor.setOpen} />
      ) : null}
    </div>
  );
}

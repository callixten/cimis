'use client';

import { PageHeader } from '@/components/layout/PageHeader';
import { Badge, Card, CardContent, ErrorState, SkeletonTable, TableWrapper, Td, Th, Tr } from '@/components/ui';
import { useRoles } from '@/hooks/rq/useAdminUsers';
import { errorMessage } from '@/lib/api/client';

const LEVEL_LABEL = { NATIONAL: 'National', DISTRICT: 'District', SECTOR: 'Sector', SCHOOL: 'School' } as const;

/**
 * Roles are fixed by the system (each one is wired into the route table and the scope rules), so
 * this page explains them; a person's role is changed on their account.
 */
export default function AdminRolesPage() {
  const roles = useRoles();

  return (
    <>
      <PageHeader
        title="Roles"
        description="What each role does and the unit it is tied to. Assign a role from the person's account."
      />
      <Card>
        <CardContent className="pt-4">
          {roles.isLoading ? (
            <SkeletonTable />
          ) : roles.isError ? (
            <ErrorState message={errorMessage(roles.error, 'Could not load the roles')} onRetry={() => void roles.refetch()} />
          ) : (
            <TableWrapper>
              <thead>
                <tr>
                  <Th>Role</Th>
                  <Th>Tied to</Th>
                  <Th>Responsibilities</Th>
                  <Th numeric>Active accounts</Th>
                </tr>
              </thead>
              <tbody>
                {(roles.data ?? []).map((r) => (
                  <Tr key={r.role}>
                    <Td className="whitespace-nowrap font-medium text-slate-900">{r.label}</Td>
                    <Td>
                      <Badge tone="brand">{LEVEL_LABEL[r.scopeLevel]}</Badge>
                    </Td>
                    <Td className="min-w-64">{r.responsibilities}</Td>
                    <Td numeric>{r.activeUsers.toLocaleString('en-GB')}</Td>
                  </Tr>
                ))}
              </tbody>
            </TableWrapper>
          )}
        </CardContent>
      </Card>
    </>
  );
}

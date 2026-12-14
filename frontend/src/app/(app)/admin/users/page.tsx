'use client';

import { useDeferredValue, useState } from 'react';
import { KeyRound, UserPlus } from 'lucide-react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Button, Card, CardContent, Empty, ErrorState, Pagination, SkeletonTable } from '@/components/ui';
import { useAdminUsers } from '@/hooks/rq/useAdminUsers';
import { errorMessage } from '@/lib/api/client';
import type { AdminUser, UserFilters as Filters } from '@/types/admin';
import { BulkResetDialog } from './BulkResetDialog';
import { ResetPasswordDialog } from './ResetPasswordDialog';
import { UserFilters } from './UserFilters';
import { UserFormDialog } from './UserFormDialog';
import { UsersTable } from './UsersTable';

export default function AdminUsersPage() {
  const [filters, setFilters] = useState<Filters>({});
  const [page, setPage] = useState(0);
  const deferred = useDeferredValue(filters);
  const users = useAdminUsers(deferred, page);
  const [editing, setEditing] = useState<AdminUser | null>(null);
  const [formOpen, setFormOpen] = useState(false);
  const [resetting, setResetting] = useState<AdminUser | null>(null);
  const [bulkOpen, setBulkOpen] = useState(false);

  const openForm = (user: AdminUser | null) => {
    setEditing(user);
    setFormOpen(true);
  };

  return (
    <>
      <PageHeader
        title="Accounts"
        description="Every person who signs in to CIMIS, with the role and unit that decide what they see."
        actions={
          <div className="flex flex-wrap gap-2">
            <Button variant="outline" onClick={() => setBulkOpen(true)}>
              <KeyRound className="h-4 w-4" aria-hidden />
              Reset a level&rsquo;s passwords
            </Button>
            <Button onClick={() => openForm(null)}>
              <UserPlus className="h-4 w-4" aria-hidden />
              New account
            </Button>
          </div>
        }
      />

      <Card>
        <CardContent className="space-y-4 pt-4">
          <UserFilters
            value={filters}
            onChange={(next) => {
              setFilters(next);
              setPage(0);
            }}
          />
          {users.isLoading ? (
            <SkeletonTable />
          ) : users.isError ? (
            <ErrorState message={errorMessage(users.error, 'Could not load the accounts')} onRetry={() => void users.refetch()} />
          ) : users.data && users.data.content.length > 0 ? (
            <>
              <UsersTable users={users.data.content} onEdit={openForm} onResetPassword={setResetting} />
              <Pagination
                page={page}
                totalPages={users.data.totalPages}
                totalElements={users.data.totalElements}
                onPageChange={setPage}
              />
            </>
          ) : (
            <Empty title="No accounts match" hint="Change the filters, or create an account." />
          )}
        </CardContent>
      </Card>

      <UserFormDialog open={formOpen} user={editing} onOpenChange={setFormOpen} />
      <ResetPasswordDialog user={resetting} onClose={() => setResetting(null)} />
      <BulkResetDialog open={bulkOpen} onOpenChange={setBulkOpen} />
    </>
  );
}

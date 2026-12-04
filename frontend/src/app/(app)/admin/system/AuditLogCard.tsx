'use client';

import { useDeferredValue, useState } from 'react';

import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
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
import { useAuditLog } from '@/hooks/rq/useAdminSystem';
import { errorMessage } from '@/lib/api/client';
import type { AuditFilters } from '@/types/admin';

const FILTERS: { key: keyof AuditFilters; label: string; type: string; placeholder?: string }[] = [
  { key: 'actor', label: 'Who', type: 'search', placeholder: 'Username or name' },
  { key: 'action', label: 'Action', type: 'search', placeholder: 'e.g. USER_ or VIEW_AS' },
  { key: 'entityType', label: 'Entity', type: 'search', placeholder: 'e.g. TEACHING_RECORD' },
  { key: 'from', label: 'From', type: 'date' },
  { key: 'to', label: 'To', type: 'date' },
];

/** Who did what, newest first. Actions taken while viewing as a level end in "[as …]". */
export function AuditLogCard() {
  const [filters, setFilters] = useState<AuditFilters>({});
  const [page, setPage] = useState(0);
  const log = useAuditLog(useDeferredValue(filters), page);

  return (
    <Card>
      <CardHeader>
        <CardTitle>Audit log</CardTitle>
        <CardDescription>Every state change, by whom and when (Kigali time).</CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="grid gap-2 sm:grid-cols-3 lg:grid-cols-5">
          {FILTERS.map((f) => (
            <Input
              key={f.key}
              type={f.type}
              aria-label={f.label}
              placeholder={f.placeholder}
              value={filters[f.key] ?? ''}
              onChange={(e) => {
                setFilters({ ...filters, [f.key]: e.target.value });
                setPage(0);
              }}
            />
          ))}
        </div>

        {log.isLoading ? (
          <SkeletonTable />
        ) : log.isError ? (
          <ErrorState message={errorMessage(log.error, 'Could not load the audit log')} onRetry={() => void log.refetch()} />
        ) : log.data && log.data.content.length > 0 ? (
          <>
            <TableWrapper>
              <thead>
                <tr>
                  <Th>When</Th>
                  <Th>Who</Th>
                  <Th>Action</Th>
                  <Th>Detail</Th>
                </tr>
              </thead>
              <tbody>
                {log.data.content.map((r) => (
                  <Tr key={r.id}>
                    <Td className="whitespace-nowrap tabular-nums">
                      {new Date(r.occurredAt).toLocaleString('en-GB', { timeZone: 'Africa/Kigali' })}
                    </Td>
                    <Td className="whitespace-nowrap">{r.actorName ?? r.actorUsername ?? 'System'}</Td>
                    <Td>
                      <p className="font-mono text-xs text-slate-900">{r.action}</p>
                      <p className="text-xs text-slate-500">{r.entityType}</p>
                    </Td>
                    <Td className="min-w-64 text-xs">{r.detail ?? '—'}</Td>
                  </Tr>
                ))}
              </tbody>
            </TableWrapper>
            <Pagination
              page={page}
              totalPages={log.data.totalPages}
              totalElements={log.data.totalElements}
              onPageChange={setPage}
            />
          </>
        ) : (
          <Empty title="No entries match" hint="Widen the dates or clear a filter." />
        )}
      </CardContent>
    </Card>
  );
}

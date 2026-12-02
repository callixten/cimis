'use client';

import { useState } from 'react';
import { FileText, Plus } from 'lucide-react';

import { PageHeader } from '@/components/layout/PageHeader';
import { Badge, Button, Card, Empty, ErrorState, Pagination, SkeletonTable, statusTone } from '@/components/ui';
import { useDocuments } from '@/hooks/rq/useTeacher';
import { errorMessage } from '@/lib/api/client';
import { shortDate } from '@/lib/format';
import { cn } from '@/lib/utils';
import type { DocumentType } from '@/types';

const FILTERS: { id: DocumentType | 'ALL'; label: string }[] = [
  { id: 'ALL', label: 'All' },
  { id: 'LESSON_PLAN', label: 'Lesson Plan' },
  { id: 'UNIT_PLAN', label: 'Unit Plan' },
  { id: 'SCHEME_OF_WORK', label: 'Scheme of Work' },
  { id: 'ASSESSMENT', label: 'Assessment' },
  { id: 'TEACHING_NOTES', label: 'Teaching Notes' },
];

/**
 * My Documents (proposal 11d). Listing only in this skeleton: generating schemes of work and
 * lesson plans from the curriculum (DOCX/PDF) is the Document Generation Engine, next.
 */
export default function DocumentsPage() {
  const [filter, setFilter] = useState<DocumentType | 'ALL'>('ALL');
  const [page, setPage] = useState(0);
  const type = filter === 'ALL' ? undefined : filter;
  const { data, isLoading, isError, error, refetch } = useDocuments(type, page);

  return (
    <div className="space-y-4">
      <PageHeader
        title="My documents"
        description="All your pedagogical documents in one place"
        actions={
          <Button disabled title="Document generation comes with the Planning Engine">
            <Plus className="h-4 w-4" aria-hidden />
            New document
          </Button>
        }
      />

      <div className="flex flex-wrap gap-2" role="group" aria-label="Document type">
        {FILTERS.map((f) => (
          <button
            key={f.id}
            type="button"
            aria-pressed={filter === f.id}
            onClick={() => {
              setFilter(f.id);
              setPage(0);
            }}
            className={cn(
              'min-h-9 rounded-md border px-3 text-sm font-medium transition-colors',
              filter === f.id ? 'border-brand bg-brand text-white' : 'border-slate-300 bg-white text-slate-600 hover:bg-slate-50',
            )}
          >
            {f.label}
          </button>
        ))}
      </div>

      <Card>
        {isLoading ? (
          <SkeletonTable rows={4} columns={2} />
        ) : isError || !data ? (
          <ErrorState message={errorMessage(error)} onRetry={() => void refetch()} />
        ) : data.content.length === 0 ? (
          <Empty title="No documents" hint="Generated schemes of work and lesson plans will appear here." />
        ) : (
          <ul className="divide-y divide-slate-100">
            {data.content.map((d) => (
              <li key={d.id} className="flex items-center gap-3 p-4">
                <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-md bg-brand-light text-brand">
                  <FileText className="h-5 w-5" aria-hidden />
                </span>
                <div className="min-w-0 flex-1">
                  <p className="truncate font-medium text-slate-900">{d.title}</p>
                  <p className="text-xs text-slate-500">
                    {d.docTypeLabel}
                    {d.subjectName ? ` · ${d.subjectName}` : ''} · {shortDate(d.updatedAt.slice(0, 10))}
                  </p>
                </div>
                <Badge tone={statusTone(d.status)}>{d.status === 'FINAL' ? 'Final' : 'Draft'}</Badge>
              </li>
            ))}
          </ul>
        )}
      </Card>
      {data ? (
        <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPageChange={setPage} />
      ) : null}
    </div>
  );
}

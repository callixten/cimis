'use client';

import { ChevronLeft, ChevronRight } from 'lucide-react';

import { Button } from './button';

export function Pagination({
  page,
  totalPages,
  totalElements,
  onPageChange,
}: {
  page: number;
  totalPages: number;
  totalElements: number;
  onPageChange: (page: number) => void;
}) {
  if (totalElements === 0) return null;

  return (
    <div className="flex items-center justify-between gap-3 border-t border-slate-100 px-3 py-2.5">
      <p className="text-xs text-slate-500">
        Page {page + 1} of {Math.max(totalPages, 1)} · {totalElements} record
        {totalElements === 1 ? '' : 's'}
      </p>
      <div className="flex gap-1.5">
        <Button
          variant="outline"
          size="sm"
          onClick={() => onPageChange(page - 1)}
          disabled={page <= 0}
          aria-label="Previous page"
        >
          <ChevronLeft className="h-4 w-4" aria-hidden />
        </Button>
        <Button
          variant="outline"
          size="sm"
          onClick={() => onPageChange(page + 1)}
          disabled={page + 1 >= totalPages}
          aria-label="Next page"
        >
          <ChevronRight className="h-4 w-4" aria-hidden />
        </Button>
      </div>
    </div>
  );
}

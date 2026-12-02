import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { teachingRecordsApi } from '@/lib/api/teachingRecords';
import type { CreateTeachingRecord } from '@/types';
import { queryKeys } from './keys';

export function useMyRecords(page: number) {
  return useQuery({ queryKey: queryKeys.records.mine(page), queryFn: () => teachingRecordsApi.mine(page) });
}

export function usePendingRecords(page: number) {
  return useQuery({ queryKey: queryKeys.records.pending(page), queryFn: () => teachingRecordsApi.pending(page) });
}

/**
 * Every record change can move a progress figure, so each mutation invalidates the records and
 * the whole teacher area - a stale dashboard after a validation is exactly the bug to avoid.
 */
function useInvalidateProgress() {
  const queryClient = useQueryClient();
  return () => {
    void queryClient.invalidateQueries({ queryKey: queryKeys.records.all });
    void queryClient.invalidateQueries({ queryKey: queryKeys.teacher.all });
    void queryClient.invalidateQueries({ queryKey: queryKeys.notifications.all });
  };
}

export function useRecordLesson() {
  const invalidate = useInvalidateProgress();
  return useMutation({
    mutationFn: (body: CreateTeachingRecord) => teachingRecordsApi.create(body),
    onSuccess: invalidate,
  });
}

export function useValidateRecord() {
  const invalidate = useInvalidateProgress();
  return useMutation({ mutationFn: (id: string) => teachingRecordsApi.validate(id), onSuccess: invalidate });
}

export function useRejectRecord() {
  const invalidate = useInvalidateProgress();
  return useMutation({
    mutationFn: ({ id, reason }: { id: string; reason: string }) => teachingRecordsApi.reject(id, reason),
    onSuccess: invalidate,
  });
}

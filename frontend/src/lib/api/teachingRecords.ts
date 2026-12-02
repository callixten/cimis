import client from './client';
import type { CreateTeachingRecord, Page, TeachingRecord } from '@/types';

export const teachingRecordsApi = {
  create: (body: CreateTeachingRecord) =>
    client.post<TeachingRecord>('/teaching-records', body).then((r) => r.data),
  mine: (page: number) =>
    client.get<Page<TeachingRecord>>('/teaching-records/mine', { params: { page, size: 10 } }).then((r) => r.data),
  pending: (page: number) =>
    client.get<Page<TeachingRecord>>('/teaching-records/pending', { params: { page, size: 20 } }).then((r) => r.data),
  validate: (id: string) => client.post<TeachingRecord>(`/teaching-records/${id}/validate`).then((r) => r.data),
  reject: (id: string, reason: string) =>
    client.post<TeachingRecord>(`/teaching-records/${id}/reject`, { reason }).then((r) => r.data),
};

import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { adminOrgApi } from '@/lib/api/admin';
import type { OrgUnitBody, OrgUnitFilters, OrgUnitKind, UnitLevel } from '@/types/admin';
import { queryKeys } from './keys';

export function useOrgUnits(level: OrgUnitKind, filters: OrgUnitFilters, page: number) {
  return useQuery({
    queryKey: queryKeys.admin.org(level, filters, page),
    queryFn: () => adminOrgApi.list(level, filters, page),
    placeholderData: keepPreviousData,
  });
}

/**
 * Active units for a picker. Provinces and districts are short national lists (a province
 * narrows the districts). Sectors and schools need their parent: the backend refuses a national
 * list of them, so the query waits until one is chosen.
 */
export function useOrgLookup(level: OrgUnitKind, parentId?: string) {
  return useQuery({
    queryKey: queryKeys.admin.lookup(level, parentId),
    queryFn: () => adminOrgApi.lookup(level, parentId),
    enabled: level === 'PROVINCE' || level === 'DISTRICT' || Boolean(parentId),
    staleTime: 60_000,
  });
}

function useInvalidateOrg() {
  const queryClient = useQueryClient();
  return () => {
    void queryClient.invalidateQueries({ queryKey: queryKeys.admin.orgAll });
    void queryClient.invalidateQueries({ queryKey: queryKeys.admin.lookupAll });
    void queryClient.invalidateQueries({ queryKey: queryKeys.admin.status });
  };
}

export function useSaveOrgUnit() {
  const invalidate = useInvalidateOrg();
  return useMutation({
    mutationFn: ({ level, id, body }: { level: UnitLevel; id?: string; body: OrgUnitBody }) =>
      id ? adminOrgApi.update(level, id, body) : adminOrgApi.create(level, body),
    onSuccess: invalidate,
  });
}

export function useSetOrgUnitActive() {
  const invalidate = useInvalidateOrg();
  return useMutation({
    mutationFn: ({ level, id, active }: { level: UnitLevel; id: string; active: boolean }) =>
      adminOrgApi.setActive(level, id, active),
    onSuccess: invalidate,
  });
}

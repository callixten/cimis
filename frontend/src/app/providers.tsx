'use client';

import { useState } from 'react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Toaster } from 'sonner';

import { AcademicYearProvider } from '@/context/AcademicYearContext';
import { AuthProvider } from '@/context/AuthContext';

/**
 * Client-side providers for the whole app.
 *
 * <p>The QueryClient is created inside `useState`, not at module scope: a module-level client
 * would be shared across every request the Node server handles.
 */
export function Providers({ children }: { children: React.ReactNode }) {
  const [queryClient] = useState(
    () =>
      new QueryClient({
        defaultOptions: {
          queries: { retry: 1, refetchOnWindowFocus: false, staleTime: 0 },
          mutations: { retry: 0 },
        },
      }),
  );

  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <AcademicYearProvider>
          {children}
          <Toaster position="top-center" richColors closeButton />
        </AcademicYearProvider>
      </AuthProvider>
    </QueryClientProvider>
  );
}

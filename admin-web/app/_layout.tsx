import React, { useEffect, useState } from 'react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Slot } from 'expo-router';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { subscribeAuthState } from '../src/api/auth.api';
import { useAuthStore } from '../src/store/authStore';

export default function RootLayout() {
  const [queryClient] = useState(
    () =>
      new QueryClient({
        defaultOptions: {
          queries: {
            retry: 1,
            staleTime: 15_000,
          },
        },
      }),
  );

  useEffect(() => {
    const unsubscribe = subscribeAuthState(
      (token, user) => {
        const store = useAuthStore.getState();
        store.login(token, user);
        store.setHydrated(true);
      },
      () => {
        const store = useAuthStore.getState();
        store.logout();
        store.setHydrated(true);
      },
    );
    return unsubscribe;
  }, []);

  return (
    <SafeAreaProvider>
      <QueryClientProvider client={queryClient}>
        <Slot />
      </QueryClientProvider>
    </SafeAreaProvider>
  );
}

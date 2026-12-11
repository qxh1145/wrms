import { queryClient } from './query-client';
import { router } from './router';
import { initializeWebApi } from '../api/client';

export function initializeApiForWeb(): void {
  initializeWebApi(() => {
    queryClient.clear();
    const normalizedPath = window.location.pathname.replace(/\/+$/, '') || '/';
    if (normalizedPath !== '/login') {
      void router.navigate('/login', { replace: true });
    }
  });
}

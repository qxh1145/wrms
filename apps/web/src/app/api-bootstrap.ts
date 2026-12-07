import { queryClient } from './query-client';
import { router } from './router';
import { initializeWebApi } from '../api/client';

export function initializeApiForWeb(): void {
  initializeWebApi(() => {
    queryClient.clear();
    if (window.location.pathname !== '/login') {
      void router.navigate('/login', { replace: true });
    }
  });
}

import { QueryClientProvider } from '@tanstack/react-query';
import { ConfigProvider } from 'antd';
// `antd/locale/vi_VN` is CommonJS: Vite 8 imports it as `{ default: … }`, so
// Ant Design silently falls back to English. The `es` build works.
import viVN from 'antd/es/locale/vi_VN';
import { RouterProvider } from 'react-router';

import { queryClient } from './query-client';
import { router } from './router';
import { webTheme } from './theme';

export function App() {
  return (
    <ConfigProvider
      locale={viVN}
      theme={webTheme}
      // Dialogs hard-code "Close" on this button and ignore the locale.
      modal={{ closable: { 'aria-label': viVN.global?.close } }}
    >
      <QueryClientProvider client={queryClient}>
        <RouterProvider router={router} />
      </QueryClientProvider>
    </ConfigProvider>
  );
}

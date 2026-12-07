import { QueryClientProvider } from '@tanstack/react-query';
import { ConfigProvider } from 'antd';
import viVN from 'antd/locale/vi_VN';
import { RouterProvider } from 'react-router';

import { queryClient } from './query-client';
import { router } from './router';
import { webTheme } from './theme';

export function App() {
  return (
    <ConfigProvider locale={viVN} theme={webTheme}>
      <QueryClientProvider client={queryClient}>
        <RouterProvider router={router} />
      </QueryClientProvider>
    </ConfigProvider>
  );
}

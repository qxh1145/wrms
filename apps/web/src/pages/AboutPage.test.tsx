import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import type { ConfigProjectionResponse } from '@cfrms/api-client';

import { AboutPage } from './AboutPage';

describe('AboutPage', () => {
  it('reads the source link and running commit from API configuration', () => {
    const config = {
      sourceUrl: 'https://example.test/wrms',
      commit: 'abc1234',
    } satisfies Pick<ConfigProjectionResponse, 'sourceUrl' | 'commit'>;

    render(<AboutPage config={config} />);

    const link = screen.getByRole('link', {
      name: 'Mã nguồn (AGPL-3.0)',
    });
    expect(link).toHaveAttribute('href', config.sourceUrl);
    expect(link).toHaveAttribute('target', '_blank');
    expect(screen.getByText('abc1234')).toBeInTheDocument();
  });

  it('does not render an unsafe source URL as a link', () => {
    const config = {
      sourceUrl: 'javascript:alert(1)',
      commit: 'abc1234',
    } satisfies Pick<ConfigProjectionResponse, 'sourceUrl' | 'commit'>;

    render(<AboutPage config={config} />);

    expect(
      screen.queryByRole('link', { name: 'Mã nguồn (AGPL-3.0)' }),
    ).not.toBeInTheDocument();
    expect(
      screen.getByText('Địa chỉ mã nguồn trong cấu hình không hợp lệ.'),
    ).toBeInTheDocument();
  });
});

import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { ApiNetworkError, ApiRequestError } from '../api/errors';
import { ApiErrorPanel } from './ApiErrorPanel';

describe('ApiErrorPanel', () => {
  it('shows the common API message and field-level errors', () => {
    render(
      <ApiErrorPanel
        error={
          new ApiRequestError(400, {
            message: 'Dữ liệu chưa hợp lệ.',
            fields: [
              { field: 'source', message: 'Nguồn ảnh không hợp lệ.' },
              { field: 'file', message: 'Tệp không phải ảnh.' },
            ],
          })
        }
      />,
    );

    expect(screen.getByText('Dữ liệu chưa hợp lệ.')).toBeInTheDocument();
    expect(
      screen.getByText('Nguồn ảnh không hợp lệ.', { exact: false }),
    ).toBeInTheDocument();
    expect(
      screen.getByText('Tệp không phải ảnh.', { exact: false }),
    ).toBeInTheDocument();
  });

  it('shows server unreachable message for ApiNetworkError and generic load failure for non-network TypeError', () => {
    const { rerender } = render(
      <ApiErrorPanel error={new ApiNetworkError(new TypeError('Failed to fetch'))} />,
    );

    expect(
      screen.getByText('Không thể kết nối đến máy chủ. Vui lòng thử lại.'),
    ).toBeInTheDocument();

    rerender(<ApiErrorPanel error={new TypeError('unexpected coding error')} />);

    expect(
      screen.getByText('Không thể tải dữ liệu. Vui lòng thử lại.'),
    ).toBeInTheDocument();
    expect(
      screen.queryByText('Không thể kết nối đến máy chủ. Vui lòng thử lại.'),
    ).not.toBeInTheDocument();

    rerender(<ApiErrorPanel error={new ApiRequestError(500, { message: '   ' })} />);

    expect(
      screen.getByText('Không thể tải dữ liệu. Vui lòng thử lại.'),
    ).toBeInTheDocument();
  });
});

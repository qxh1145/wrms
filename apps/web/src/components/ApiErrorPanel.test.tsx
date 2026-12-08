import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { ApiRequestError } from '../api/errors';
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
});

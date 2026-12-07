import { Alert } from 'antd';

import { ApiRequestError } from '../api/errors';

interface ApiErrorPanelProps {
  error: unknown;
}

export function ApiErrorPanel({ error }: ApiErrorPanelProps) {
  const apiError = error instanceof ApiRequestError ? error.apiError : undefined;
  const message =
    apiError?.message ??
    (error instanceof TypeError
      ? 'Không thể kết nối đến máy chủ. Vui lòng thử lại.'
      : 'Không thể tải dữ liệu. Vui lòng thử lại.');
  const fields = apiError?.fields ?? [];

  return (
    <Alert
      type="error"
      showIcon
      title={message}
      description={
        fields.length > 0 ? (
          <ul className="api-error-fields">
            {fields.map((field, index) => (
              <li key={`${field.field}-${index}`}>
                <strong>{field.field}:</strong> {field.message}
              </li>
            ))}
          </ul>
        ) : undefined
      }
    />
  );
}

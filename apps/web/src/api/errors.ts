import type { ApiError, ApiErrorField } from '@cfrms/api-client';

export type ApiErrorInfo = Pick<ApiError, 'message' | 'fields'> &
  Partial<Pick<ApiError, 'code'>>;
type ApiErrorFieldInfo = Pick<ApiErrorField, 'field' | 'message'>;

export class ApiRequestError extends Error {
  readonly status: number;
  readonly apiError: ApiErrorInfo | undefined;

  constructor(status: number, apiError?: ApiErrorInfo) {
    super(apiError?.message ?? `Máy chủ trả về lỗi HTTP ${status}.`);
    this.name = 'ApiRequestError';
    this.status = status;
    this.apiError = apiError;
  }
}

export class ApiNetworkError extends Error {
  constructor(cause?: unknown) {
    super('Không thể kết nối đến máy chủ. Vui lòng thử lại.', { cause });
    this.name = 'ApiNetworkError';
  }
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

function isApiErrorField(value: unknown): value is ApiErrorFieldInfo {
  return (
    isRecord(value) &&
    typeof value.field === 'string' &&
    typeof value.message === 'string'
  );
}

export function isApiErrorInfo(value: unknown): value is ApiErrorInfo {
  if (!isRecord(value) || typeof value.message !== 'string') {
    return false;
  }

  if (value.code !== undefined && typeof value.code !== 'string') {
    return false;
  }

  if (value.fields === undefined || value.fields === null) {
    return true;
  }

  return Array.isArray(value.fields) && value.fields.every(isApiErrorField);
}

export function isRecordValue(value: unknown): value is Record<string, unknown> {
  return isRecord(value);
}

/**
 * Extracts data from a 2xx generated API response or throws {@link ApiRequestError}.
 */
export function unwrapApiResponse<
  TResponse extends { status: number; data: unknown },
>(
  response: TResponse,
): Extract<TResponse, { status: 200 | 201 | 202 | 204 }>['data'] {
  if (response.status >= 200 && response.status < 300) {
    return response.data as Extract<
      TResponse,
      { status: 200 | 201 | 202 | 204 }
    >['data'];
  }

  throw new ApiRequestError(
    response.status,
    isApiErrorInfo(response.data) ? response.data : undefined,
  );
}

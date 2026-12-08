import { getConfig, type ConfigProjectionResponse } from '@cfrms/api-client';

import { unwrapApiResponse } from './errors';

export async function fetchClientConfig(): Promise<ConfigProjectionResponse> {
  return unwrapApiResponse(await getConfig());
}

import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  createAdminCategory as createAdminCategoryRequest,
  createAdminDomain as createAdminDomainRequest,
  hideAdminCategory as hideAdminCategoryRequest,
  hideAdminDomain as hideAdminDomainRequest,
  listAdminDomains as listAdminDomainsRequest,
  unhideAdminCategory as unhideAdminCategoryRequest,
  unhideAdminDomain as unhideAdminDomainRequest,
  updateAdminCategory as updateAdminCategoryRequest,
  updateAdminDomain as updateAdminDomainRequest,
} from '@cfrms/api-client';

import {
  createAdminCategory,
  createAdminDomain,
  fetchAdminCatalog,
  hideAdminCategory,
  hideAdminDomain,
  unhideAdminCategory,
  unhideAdminDomain,
  updateAdminCategory,
  updateAdminDomain,
} from './adminCatalog';
import { ApiRequestError } from './errors';

vi.mock('@cfrms/api-client', () => ({
  listAdminDomains: vi.fn(),
  createAdminDomain: vi.fn(),
  updateAdminDomain: vi.fn(),
  hideAdminDomain: vi.fn(),
  unhideAdminDomain: vi.fn(),
  createAdminCategory: vi.fn(),
  updateAdminCategory: vi.fn(),
  hideAdminCategory: vi.fn(),
  unhideAdminCategory: vi.fn(),
}));

const DOMAIN_ID = '11111111-1111-1111-1111-111111111111';
const CATEGORY_ID = '22222222-2222-2222-2222-222222222222';

function noContent(status = 204) {
  return { data: undefined, status, headers: new Headers() } as never;
}

function apiError(status: number, code: string, message: string) {
  return { data: { code, message, fields: null }, status, headers: new Headers() } as never;
}

describe('adminCatalog api wrappers', () => {
  beforeEach(() => {
    vi.mocked(listAdminDomainsRequest).mockReset();
    vi.mocked(createAdminDomainRequest).mockReset();
    vi.mocked(updateAdminDomainRequest).mockReset();
    vi.mocked(hideAdminDomainRequest).mockReset();
    vi.mocked(unhideAdminDomainRequest).mockReset();
    vi.mocked(createAdminCategoryRequest).mockReset();
    vi.mocked(updateAdminCategoryRequest).mockReset();
    vi.mocked(hideAdminCategoryRequest).mockReset();
    vi.mocked(unhideAdminCategoryRequest).mockReset();
  });

  it('unwraps the catalog list and calls each generated command with the given payload', async () => {
    const domain = {
      id: DOMAIN_ID,
      code: 'RAC_VE_SINH',
      name: 'Rác và vệ sinh môi trường',
      pilot: true,
      hiddenAt: null,
      categories: [{ id: CATEGORY_ID, code: 'RAC_TON_DONG', name: 'Rác tồn đọng', hiddenAt: null }],
    };
    vi.mocked(listAdminDomainsRequest).mockResolvedValueOnce({
      data: { items: [domain] },
      status: 200,
      headers: new Headers(),
    });
    expect(await fetchAdminCatalog()).toEqual([domain]);

    vi.mocked(createAdminDomainRequest).mockResolvedValueOnce(noContent(201));
    await createAdminDomain({ code: 'CAY_XANH', name: 'Cây xanh' });
    expect(createAdminDomainRequest).toHaveBeenCalledWith({ code: 'CAY_XANH', name: 'Cây xanh' });

    vi.mocked(updateAdminDomainRequest).mockResolvedValueOnce(noContent());
    await updateAdminDomain(DOMAIN_ID, { name: 'Tên mới' });
    expect(updateAdminDomainRequest).toHaveBeenCalledWith(DOMAIN_ID, { name: 'Tên mới' });

    vi.mocked(hideAdminDomainRequest).mockResolvedValueOnce(noContent());
    await hideAdminDomain(DOMAIN_ID);
    expect(hideAdminDomainRequest).toHaveBeenCalledWith(DOMAIN_ID);

    vi.mocked(unhideAdminDomainRequest).mockResolvedValueOnce(noContent());
    await unhideAdminDomain(DOMAIN_ID);
    expect(unhideAdminDomainRequest).toHaveBeenCalledWith(DOMAIN_ID);

    vi.mocked(createAdminCategoryRequest).mockResolvedValueOnce(noContent(201));
    await createAdminCategory({ domainId: DOMAIN_ID, name: 'Loại mới' });
    expect(createAdminCategoryRequest).toHaveBeenCalledWith({ domainId: DOMAIN_ID, name: 'Loại mới' });

    vi.mocked(updateAdminCategoryRequest).mockResolvedValueOnce(noContent());
    await updateAdminCategory(CATEGORY_ID, { name: 'Loại đổi tên' });
    expect(updateAdminCategoryRequest).toHaveBeenCalledWith(CATEGORY_ID, { name: 'Loại đổi tên' });

    vi.mocked(hideAdminCategoryRequest).mockResolvedValueOnce(noContent());
    await hideAdminCategory(CATEGORY_ID);
    expect(hideAdminCategoryRequest).toHaveBeenCalledWith(CATEGORY_ID);

    vi.mocked(unhideAdminCategoryRequest).mockResolvedValueOnce(noContent());
    await unhideAdminCategory(CATEGORY_ID);
    expect(unhideAdminCategoryRequest).toHaveBeenCalledWith(CATEGORY_ID);
  });

  it('throws ApiRequestError carrying the backend error code', async () => {
    vi.mocked(hideAdminDomainRequest).mockResolvedValueOnce(
      apiError(409, 'PILOT_DOMAIN_PROTECTED', 'Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị.'),
    );
    await expect(hideAdminDomain(DOMAIN_ID)).rejects.toMatchObject({
      status: 409,
      apiError: { code: 'PILOT_DOMAIN_PROTECTED' },
    });

    vi.mocked(unhideAdminCategoryRequest).mockResolvedValueOnce(
      apiError(409, 'INVALID_STATE', 'Loại phản ánh hiện không bị ẩn.'),
    );
    await expect(unhideAdminCategory(CATEGORY_ID)).rejects.toBeInstanceOf(ApiRequestError);

    vi.mocked(createAdminDomainRequest).mockResolvedValueOnce(
      apiError(409, 'ALREADY_EXISTS', 'Mã Lĩnh vực đã tồn tại.'),
    );
    await expect(createAdminDomain({ code: 'RAC_VE_SINH', name: 'Trùng' })).rejects.toMatchObject({
      apiError: { code: 'ALREADY_EXISTS' },
    });
  });
});

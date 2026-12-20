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
  type AdminCategoryItem,
  type AdminCreateCategoryRequest,
  type AdminCreateDomainRequest,
  type AdminDomainItem,
  type AdminUpdateCategoryRequest,
  type AdminUpdateDomainRequest,
} from '@cfrms/api-client';

import { unwrapApiResponse } from './errors';

export type {
  AdminCategoryItem,
  AdminCreateCategoryRequest,
  AdminCreateDomainRequest,
  AdminDomainItem,
  AdminUpdateCategoryRequest,
  AdminUpdateDomainRequest,
};

export const ADMIN_CATALOG_QUERY_KEY = ['admin-catalog'] as const;

export async function fetchAdminCatalog(): Promise<AdminDomainItem[]> {
  const response = unwrapApiResponse(await listAdminDomainsRequest());
  return response.items;
}

export async function createAdminDomain(
  payload: AdminCreateDomainRequest,
): Promise<void> {
  unwrapApiResponse(await createAdminDomainRequest(payload));
}

export async function updateAdminDomain(
  id: string,
  payload: AdminUpdateDomainRequest,
): Promise<void> {
  unwrapApiResponse(await updateAdminDomainRequest(id, payload));
}

export async function hideAdminDomain(id: string): Promise<void> {
  unwrapApiResponse(await hideAdminDomainRequest(id));
}

export async function unhideAdminDomain(id: string): Promise<void> {
  unwrapApiResponse(await unhideAdminDomainRequest(id));
}

export async function createAdminCategory(
  payload: AdminCreateCategoryRequest,
): Promise<void> {
  unwrapApiResponse(await createAdminCategoryRequest(payload));
}

export async function updateAdminCategory(
  id: string,
  payload: AdminUpdateCategoryRequest,
): Promise<void> {
  unwrapApiResponse(await updateAdminCategoryRequest(id, payload));
}

export async function hideAdminCategory(id: string): Promise<void> {
  unwrapApiResponse(await hideAdminCategoryRequest(id));
}

export async function unhideAdminCategory(id: string): Promise<void> {
  unwrapApiResponse(await unhideAdminCategoryRequest(id));
}

import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  deleteMyAvatar,
  updateMe,
  uploadMyAvatar,
  type MeProfile,
} from './auth';
import { getAuthenticatedWebFetch } from './client';
import { ApiRequestError } from './errors';

vi.mock('./client', () => ({
  getAuthenticatedWebFetch: vi.fn(),
}));

const mockedGetFetch = vi.mocked(getAuthenticatedWebFetch);

const SAMPLE_ME: MeProfile = {
  id: '11111111-1111-1111-1111-111111111111',
  username: 'leader.one',
  fullName: 'Lê Thị Lãnh Đạo',
  role: 'WARD_LEADER',
  mustChangePassword: false,
  unitId: null,
  unitCode: null,
  unitName: null,
  position: 'Phó Chủ tịch',
  yearOfBirth: 1985,
  dateOfBirth: '1985-08-15',
  phone: '0901234567',
  email: 'ld@hoaxuan.gov.vn',
  avatarUrl: '/api/v1/files/a1?sig=1',
};

describe('auth profile & avatar api wrappers', () => {
  const fetchSpy = vi.fn();

  beforeEach(() => {
    fetchSpy.mockReset();
    mockedGetFetch.mockReset();
    mockedGetFetch.mockReturnValue(fetchSpy);
  });

  it('updateMe sends PATCH JSON and validates response body', async () => {
    fetchSpy.mockResolvedValueOnce(
      new Response(JSON.stringify(SAMPLE_ME), {
        status: 200,
        headers: { 'content-type': 'application/json' },
      }),
    );

    const payload = {
      fullName: 'Lê Thị Mới',
      dateOfBirth: '1986-03-20',
      phone: null,
      email: 'moi@hoaxuan.gov.vn',
    };
    const result = await updateMe(payload);

    expect(result).toEqual(SAMPLE_ME);
    expect(fetchSpy).toHaveBeenCalledWith('/api/v1/me', {
      method: 'PATCH',
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(payload),
    });

    fetchSpy.mockResolvedValueOnce(
      new Response(JSON.stringify({ ok: true }), {
        status: 200,
        headers: { 'content-type': 'application/json' },
      }),
    );
    await expect(updateMe(payload)).rejects.toBeInstanceOf(ApiRequestError);
  });

  it('uploadMyAvatar sends FormData field file and surfaces ApiRequestError', async () => {
    fetchSpy.mockResolvedValueOnce(
      new Response(JSON.stringify(SAMPLE_ME), {
        status: 200,
        headers: { 'content-type': 'application/json' },
      }),
    );
    const file = new File([new Uint8Array([1, 2, 3])], 'avatar.png', {
      type: 'image/png',
    });

    const result = await uploadMyAvatar(file);
    expect(result).toEqual(SAMPLE_ME);
    const [url, init] = fetchSpy.mock.calls[0] as [string, RequestInit];
    expect(url).toBe('/api/v1/me/avatar');
    expect(init.method).toBe('POST');
    expect(init.body).toBeInstanceOf(FormData);
    expect((init.body as FormData).get('file')).toBe(file);

    fetchSpy.mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          code: 'UNSUPPORTED_MEDIA_TYPE',
          message: 'Định dạng ảnh không hỗ trợ.',
        }),
        { status: 415, headers: { 'content-type': 'application/json' } },
      ),
    );
    await expect(uploadMyAvatar(file)).rejects.toBeInstanceOf(ApiRequestError);
  });

  it('deleteMyAvatar sends DELETE and rejects empty 200 body', async () => {
    fetchSpy.mockResolvedValueOnce(
      new Response(JSON.stringify({ ...SAMPLE_ME, avatarUrl: null }), {
        status: 200,
        headers: { 'content-type': 'application/json' },
      }),
    );
    const result = await deleteMyAvatar();
    expect(result.avatarUrl).toBeNull();
    expect(fetchSpy).toHaveBeenCalledWith('/api/v1/me/avatar', {
      method: 'DELETE',
      headers: { Accept: 'application/json' },
    });

    fetchSpy.mockResolvedValueOnce(new Response('', { status: 200 }));
    await expect(deleteMyAvatar()).rejects.toBeInstanceOf(ApiRequestError);
  });
});

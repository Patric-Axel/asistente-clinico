import { afterEach, describe, expect, it, vi } from 'vitest';
import { ApiError } from './httpClient';
import { createApi } from './index';
import { mockApi } from './mockApi';
import { realApi } from './realApi';

describe('API selection', () => {
  afterEach(() => vi.unstubAllGlobals());

  it('uses mock API when mock mode is selected', () => {
    expect(createApi(true)).toBe(mockApi);
  });

  it('uses real implementations only for backend endpoints that exist', async () => {
    vi.stubGlobal('fetch', vi.fn());
    const api = createApi(false);

    expect(api.auth).toBe(realApi.auth);
    expect(api.doctors).toBe(realApi.doctors);
    expect(api.admin.listDoctors).toBe(realApi.admin.listDoctors);
    expect(api.admin.createDoctor).toBe(realApi.admin.createDoctor);
    await expect(api.patients.me()).rejects.toMatchObject({
      status: 501,
      code: 'FEATURE_NOT_IMPLEMENTED',
    });
    await expect(api.admin.listPatients()).rejects.toBeInstanceOf(ApiError);
    await expect(api.admin.listAppointments()).rejects.toBeInstanceOf(ApiError);
    await expect(api.appointments.availability(7, '2026-12-07')).rejects.toBeInstanceOf(ApiError);
    expect(fetch).not.toHaveBeenCalled();
  });
});

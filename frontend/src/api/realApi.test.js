import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { configureHttp } from './httpClient';
import { realApi } from './realApi';

function jsonResponse(body, status = 200) {
  return { ok: status >= 200 && status < 300, status, json: async () => body };
}

describe('realApi contract adapters', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn());
    configureHttp({ getToken: () => null, refresh: null });
  });

  afterEach(() => {
    vi.unstubAllGlobals();
    configureHttp({ getToken: () => null, refresh: null });
  });

  it('maps the backend login response and sends the documented credentials', async () => {
    fetch.mockResolvedValue(jsonResponse({
      access_token: 'access-token',
      refresh_token: 'refresh-token',
      token_type: 'Bearer',
      expires_in: 900,
      user: { id: 9, email: 'patient@example.com', role: 'PACIENTE' },
    }));

    await expect(realApi.auth.login({ email: 'patient@example.com', password: 'secret123' })).resolves.toEqual({
      accessToken: 'access-token',
      expiresIn: 900,
      role: 'PACIENTE',
      userId: 9,
      refreshToken: 'refresh-token',
    });
    expect(fetch).toHaveBeenCalledWith('/api/v1/auth/login', expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({ email: 'patient@example.com', password: 'secret123' }),
    }));
  });

  it('sends all backend patient registration fields using contract names', async () => {
    const registration = {
      email: 'ana@example.com',
      dni: '12345678',
      first_name: 'Ana',
      last_name: 'Paz',
      phone: '+51987654321',
      password: 'Clave123*',
      confirm_password: 'Clave123*',
    };
    fetch.mockResolvedValue(jsonResponse({ user_id: 9, email: registration.email, role: 'PACIENTE' }, 201));

    await expect(realApi.auth.register(registration)).resolves.toEqual({
      user_id: 9,
      email: 'ana@example.com',
      role: 'PACIENTE',
    });
    expect(fetch).toHaveBeenCalledWith('/api/v1/auth/register', expect.objectContaining({
      method: 'POST',
      body: JSON.stringify(registration),
    }));
  });

  it('sends recent chat messages to the authenticated assistant endpoint', async () => {
    const messages = [{ role: 'user', content: '¿Qué doctores están disponibles?' }];
    fetch.mockResolvedValue(jsonResponse({ response: 'Hay doctores disponibles.' }));

    await expect(realApi.assistant.sendMessages(messages)).resolves.toEqual({ response: 'Hay doctores disponibles.' });
    expect(fetch).toHaveBeenCalledWith('/api/v1/assistant/messages', expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({ messages }),
    }));
  });

  it('sends the refresh token in the documented request body', async () => {
    fetch.mockResolvedValue(jsonResponse({ access_token: 'new-access-token', token_type: 'Bearer', expires_in: 900 }));

    await expect(realApi.auth.refresh('refresh-token')).resolves.toEqual({ accessToken: 'new-access-token', expiresIn: 900 });
    expect(fetch).toHaveBeenCalledWith('/api/v1/auth/refresh', expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({ refresh_token: 'refresh-token' }),
    }));
  });

  it('normalizes the patient profile response', async () => {
    fetch.mockResolvedValue(jsonResponse({
      id: 5,
      dni: '12345678',
      first_name: 'Juan',
      last_name: 'Perez',
      phone: '+51999888777',
      created_at: '2026-12-01T10:00:00-05:00',
    }));

    await expect(realApi.patients.me()).resolves.toEqual({
      id: 5,
      dni: '12345678',
      firstName: 'Juan',
      lastName: 'Perez',
      phone: '+51999888777',
      createdAt: '2026-12-01T10:00:00-05:00',
    });
    expect(fetch).toHaveBeenCalledWith('/api/v1/patients/me', expect.any(Object));
  });

  it('normalizes the receptionist patient page and snake_case DNI filter', async () => {
    fetch.mockResolvedValue(jsonResponse({
      content: [{ id: 5, dni: '12345678', first_name: 'Juan', last_name: 'Perez', phone: null, created_at: '2026-12-01T10:00:00-05:00' }],
      page: 0,
      size: 20,
      total_elements: 1,
      total_pages: 1,
    }));

    await expect(realApi.admin.listPatients({ page: 0, size: 20, dni: '12345678' })).resolves.toEqual({
      content: [{ id: 5, dni: '12345678', firstName: 'Juan', lastName: 'Perez', phone: null, createdAt: '2026-12-01T10:00:00-05:00' }],
      page: 0,
      size: 20,
      totalElements: 1,
      totalPages: 1,
    });
    expect(fetch).toHaveBeenCalledWith('/api/v1/admin/patients?page=0&size=20&dni=12345678', expect.any(Object));
  });

  it('normalizes receptionist appointments and translates supported filters', async () => {
    fetch.mockResolvedValue(jsonResponse({
      content: [{
        appointment_id: 19,
        patient: { id: 5, dni: '12345678', first_name: 'Juan', last_name: 'Perez' },
        doctor: { id: 7, first_name: 'Elena', last_name: 'Rojas' },
        status: 'CONFIRMADA',
        start_at: '2026-12-07T09:00:00-05:00',
        end_at: '2026-12-07T09:45:00-05:00',
        created_at: '2026-12-01T10:00:00-05:00',
      }],
      page: 0,
      size: 20,
      total_elements: 1,
      total_pages: 1,
    }));

    await expect(realApi.admin.listAppointments({ page: 0, size: 20, doctorId: 7, patientId: 5, dateFrom: '2026-12-01' })).resolves.toMatchObject({
      content: [{
        appointmentId: 19,
        patient: 'Juan Perez',
        doctor: 'Elena Rojas',
        status: 'CONFIRMADA',
        startAt: '2026-12-07T09:00:00-05:00',
        endAt: '2026-12-07T09:45:00-05:00',
        createdAt: '2026-12-01T10:00:00-05:00',
      }],
      totalElements: 1,
    });
    expect(fetch).toHaveBeenCalledWith('/api/v1/admin/appointments?page=0&size=20&doctor_id=7&patient_id=5&date_from=2026-12-01', expect.any(Object));
  });

  it('normalizes the snake_case doctor list for the patient view', async () => {
    fetch.mockResolvedValue(jsonResponse({
      doctors: [{
        id: 7,
        first_name: 'Elena',
        last_name: 'Rojas',
        specialty: 'Pediatría',
        active: true,
        schedules: [{ day_of_week: 'MONDAY', start_time: '08:00', end_time: '13:00' }],
      }],
    }));

    await expect(realApi.doctors.list()).resolves.toEqual([{
      id: 7,
      fullName: 'Elena Rojas',
      specialty: 'Pediatría',
      schedules: [{ dayOfWeek: 'MONDAY', startTime: '08:00', endTime: '13:00' }],
    }]);
    expect(fetch).toHaveBeenCalledWith('/api/v1/doctors', expect.objectContaining({ method: 'GET' }));
  });

  it('normalizes the administrative doctor page and uses supported filters', async () => {
    fetch.mockResolvedValue(jsonResponse({
      content: [{
        id: 7,
        first_name: 'Elena',
        last_name: 'Rojas',
        specialty: 'Pediatría',
        active: true,
        schedules: [{
          id: 21,
          day_of_week: 'MONDAY',
          start_time: '08:00',
          end_time: '13:00',
          consultation_duration: 45,
          slot_interval: 60,
          active: true,
        }],
      }],
      page: 1,
      size: 5,
      total_elements: 6,
      total_pages: 2,
    }));

    await expect(realApi.admin.listDoctors({ page: 1, size: 5, active: true })).resolves.toEqual({
      content: [{
        doctorId: 7,
        fullName: 'Elena Rojas',
        specialty: 'Pediatría',
        active: true,
        schedules: [{
          id: 21,
          dayOfWeek: 'MONDAY',
          startTime: '08:00',
          endTime: '13:00',
          consultationDuration: 45,
          slotInterval: 60,
          active: true,
        }],
      }],
      page: 1,
      size: 5,
      totalElements: 6,
      totalPages: 2,
    });
    expect(fetch).toHaveBeenCalledWith('/api/v1/admin/doctors?page=1&size=5&active=true', expect.any(Object));
  });

  it('sends doctor registration fields in the backend snake_case contract', async () => {
    fetch.mockResolvedValue(jsonResponse({
      id: 12,
      first_name: 'Luis',
      last_name: 'Paredes',
      specialty: 'Cardiologia',
      active: true,
      schedules: [{ day_of_week: 'TUESDAY', start_time: '09:00', end_time: '14:00' }],
    }, 201));

    await expect(realApi.admin.createDoctor({
      firstName: 'Luis',
      lastName: 'Paredes',
      specialty: 'Cardiologia',
      schedules: [{ dayOfWeek: 'TUESDAY', startTime: '09:00', endTime: '14:00' }],
    })).resolves.toMatchObject({ doctorId: 12, fullName: 'Luis Paredes', specialty: 'Cardiologia' });
    expect(fetch).toHaveBeenCalledWith('/api/v1/admin/doctors', expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({
        first_name: 'Luis',
        last_name: 'Paredes',
        specialty: 'Cardiologia',
        schedules: [{ day_of_week: 'TUESDAY', start_time: '09:00', end_time: '14:00' }],
      }),
    }));
  });

  it('sends the logout refresh token with the current bearer access token', async () => {
    configureHttp({ getToken: () => 'access-token', refresh: null });
    fetch.mockResolvedValue({ ok: true, status: 204 });

    await realApi.auth.logout('refresh-token');

    expect(fetch).toHaveBeenCalledWith('/api/v1/auth/logout', expect.objectContaining({
      method: 'POST',
      headers: expect.objectContaining({ Authorization: 'Bearer access-token' }),
      body: JSON.stringify({ refresh_token: 'refresh-token' }),
    }));
  });
});

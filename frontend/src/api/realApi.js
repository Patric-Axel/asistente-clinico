import { http } from './httpClient';

// Cliente del backend real. Contratos: BACKEND_SPEC.md, sección 8 (JSON en camelCase).
export const realApi = {
  auth: {
    register: (data) => http.post('/auth/register', { body: data, auth: false }),
    login: (credentials) => http.post('/auth/login', { body: credentials, auth: false }),
    // El refresh token viaja en una cookie HttpOnly: no se envía cuerpo.
    refresh: () => http.post('/auth/refresh', { auth: false }),
    logout: () => http.post('/auth/logout', { auth: false }),
  },
  patients: {
    me: () => http.get('/patients/me'),
    byDni: (dni) => http.get(`/patients/dni/${dni}`),
  },
  doctors: {
    list: () => http.get('/doctors'),
  },
  appointments: {
    availability: (doctorId, date) => http.get('/appointments/availability', { params: { doctorId, date } }),
    reserve: (doctorId, startAt) => http.post('/appointments/reservations', { body: { doctorId, startAt } }),
    confirm: (id) => http.post(`/appointments/reservations/${id}/confirm`),
    release: (id) => http.delete(`/appointments/reservations/${id}`),
    get: (id) => http.get(`/appointments/${id}`),
    cancel: (id, reason) => http.patch(`/appointments/${id}/cancel`, { body: reason ? { reason } : {} }),
  },
  admin: {
    listPatients: (params) => http.get('/admin/patients', { params }),
    listAppointments: (params) => http.get('/admin/appointments', { params }),
    listDoctors: (params) => http.get('/admin/doctors', { params }),
    createDoctor: (data) => http.post('/admin/doctors', { body: data }),
  },
};
